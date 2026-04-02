package dev.slashdash.lrs_client.service.enrollment

import dev.slashdash.lrs_client.dto.enrollment.EnrollmentResultDTO
import dev.slashdash.lrs_client.exception.CustomConflictException
import dev.slashdash.lrs_client.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.exception.LoggedError
import dev.slashdash.lrs_client.external.dto.request.EnrollmentDTO
import dev.slashdash.lrs_client.external.dto.request.EnrollmentWithStructureDTO
import dev.slashdash.lrs_client.external.service.CourseService
import dev.slashdash.lrs_client.external.service.ProgressService
import dev.slashdash.lrs_client.model.enrollment.Enrollment
import dev.slashdash.lrs_client.repo.enrollment.EnrollmentRepo
import dev.slashdash.lrs_client.service.user.IUserService
import dev.slashdash.lrs_client.util.XapiCourseUtils
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class EnrollmentService(
  private val mainRepo: EnrollmentRepo,
  private val userService: IUserService,
  private val enrollmentJwtService: EnrollmentJwtService,
  private val xapiCourseUtils: XapiCourseUtils,
  private val courseService: CourseService,
  private val progressService: ProgressService
) : IEnrollmentService {

  override fun enroll(courseId: Long, userId: Long): EnrollmentResultDTO {
    courseService.findById(courseId)
      ?: throw LoggedError(CustomEntryNotFoundException("Course $courseId not found"))

    val user = userService.getOrCreateById(userId)

    val existingEnrollment = mainRepo.findFirstByUserIdAndCourseId(user.id, courseId)
    val enrollment = if (existingEnrollment == null) {
      val registrationUuid = UUID.randomUUID()
      try {
        mainRepo.save(
          Enrollment().apply {
            this.user = user
            this.courseId = courseId
            this.active = true
            this.registrationUuid = registrationUuid
          }
        )
      } catch (ex: DataIntegrityViolationException) {
        mainRepo.findFirstByUserIdAndCourseId(user.id, courseId)
          ?: throw ex
      }

    } else {
      if (!existingEnrollment.active) {
        existingEnrollment.active = true
        mainRepo.save(existingEnrollment)
      } else {
        existingEnrollment
      }
    }

    if (existingEnrollment == null) {
      val modules = courseService.getCourseModules(courseId)
      val request = EnrollmentWithStructureDTO(
        enrollment.id,
        enrollment.registrationUuid,
        enrollment.courseId,
        modules ?: emptyList()
      )
      progressService.newEnrollment(request)
    }

    enrollmentJwtService.assignTokenIfMissing(enrollment)

    val registrationId = enrollment.registrationUuid.toString()
    return xapiCourseUtils.getXapiCourseUrl(
      user = user,
      courseXapiId = courseId.toString(),
      registrationId = registrationId,
      enrollmentJwt = enrollment.jwt,
      activeModuleId = enrollment.activeModuleId,
    )
  }

  override fun enrollBatch(courseId: Long, userIds: List<Long>): List<EnrollmentResultDTO> {
    val duplicateIds = userIds
      .groupingBy { it }
      .eachCount()
      .filterValues { it > 1 }
      .keys
      .sorted()
    if (duplicateIds.isNotEmpty()) {
      throw LoggedError(
        CustomConflictException("Duplicate user ids in batch for courseId=$courseId: ${duplicateIds.joinToString(",")}")
      )
    }

    val alreadyEnrolledIds = userIds
      .distinct()
      .filter { userId -> mainRepo.findFirstByUserIdAndCourseId(userId, courseId) != null }
      .sorted()
    if (alreadyEnrolledIds.isNotEmpty()) {
      throw LoggedError(
        CustomConflictException(
          "Users already enrolled for courseId=$courseId: ${alreadyEnrolledIds.joinToString(",")}"
        )
      )
    }

    return userIds.map { enroll(courseId, it) }
  }

  override fun deactivate(courseId: Long, userId: Long) {
    val enrollment = mainRepo.findFirstByUserIdAndCourseId(userId, courseId) ?: throw LoggedError(
      CustomEntryNotFoundException("Enrollment not found for userId=$userId courseId=$courseId")
    )

    if (!enrollment.active) {
      throw LoggedError(CustomConflictException("User with id=$userId is already deactivated for course id=$courseId"))
    }

    enrollment.active = false
    mainRepo.save(enrollment)
  }

  override fun activate(courseId: Long, userId: Long) {
    val enrollment = mainRepo.findFirstByUserIdAndCourseId(userId, courseId) ?: throw LoggedError(
      CustomEntryNotFoundException("Enrollment not found for userId=$userId courseId=$courseId")
    )

    if (enrollment.active) {
      throw LoggedError(CustomConflictException("User with id=$userId is already activated for course id=$courseId"))
    }

    enrollment.active = true
    mainRepo.save(enrollment)
  }


  override fun getAll(): List<Enrollment> =
     mainRepo.findAllByActiveTrue()

  override fun getAllByCourse(courseId: Long): List<Enrollment> =
    mainRepo.findAllByCourseIdAndActiveTrue(courseId)

  override fun getAllByUser(userId: Long): List<Enrollment> =
    mainRepo.findAllByUserIdAndActiveTrue(userId)


  override fun getById(enrollmentId: Long): Enrollment {
    val enrollment = mainRepo.findById(enrollmentId).orElseThrow {
      LoggedError(CustomEntryNotFoundException("Enrollment not found for id=$enrollmentId"))
    }
    if (!enrollment.active) {
      throw LoggedError(CustomEntryNotFoundException("Enrollment not found for id=$enrollmentId"))
    }
    return enrollment
  }

  override fun getByUserAndCourse(userId: Long, courseId: Long): Enrollment? =
    mainRepo.findFirstByUserIdAndCourseIdAndActiveTrue(userId, courseId)

  override fun getByRegistrationUuid(registrationUuid: UUID): Enrollment? =
    mainRepo.findFirstByRegistrationUuidAndActiveTrue(registrationUuid)


  override fun existsByUserAndCourse(userId: Long, courseId: Long): Boolean =
    mainRepo.existsByUserIdAndCourseIdAndActiveTrue(userId, courseId)

  override fun countByCourse(courseId: Long): Int =
    mainRepo.countAllByCourseIdAndActiveTrue(courseId)

  override fun countByUser(userId: Long): Int =
    mainRepo.countAllByUserIdAndActiveTrue(userId)
}

