package dev.slashdash.lrs_client.controller.internal

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentInfoDTO
import dev.slashdash.lrs_client.dto.user.UserInfoDTO
import dev.slashdash.lrs_client.infrastructure.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.infrastructure.exception.LoggedError
import dev.slashdash.lrs_client.service.enrollment.IEnrollmentService
import dev.slashdash.lrs_client.service.user.IUserService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping($$"/${api.path:project/api/v1}/internal/")
class InternalRestController(
  private val enrollmentService: IEnrollmentService,
  private val userService: IUserService
) {
  @GetMapping("/enrollments/all")
  fun getAllActive(): ResponseDTO<List<EnrollmentInfoDTO>> {
    val result = enrollmentService.getAll()
    val dtos = result.map { EnrollmentInfoDTO(it) }
    return ResponseDTO.ok(dtos)
  }

  @GetMapping("/enrollments/by-course-user")
  fun getByCourseAndUser(
    @RequestParam("course_id") courseId: Long,
    @RequestParam("user_id") userId: Long,
  ): ResponseDTO<EnrollmentInfoDTO> {
    val result = enrollmentService.getByUserAndCourse(userId, courseId)
      ?: throw LoggedError(CustomEntryNotFoundException("Enrollment not found for user_id=$userId course_id=$courseId"))
    val dto = EnrollmentInfoDTO(result)
    return ResponseDTO.ok(dto)
  }

  @GetMapping("/enrollments/by-reg-uuid/{uuid}")
  fun getByRegUUID(@PathVariable uuid: UUID): ResponseDTO<EnrollmentInfoDTO> {
    val result = enrollmentService.getByRegistrationUuid(uuid)
      ?: throw LoggedError(CustomEntryNotFoundException("Enrollment not found for uuid=$uuid"))
    val dto = EnrollmentInfoDTO(result)
    return ResponseDTO.ok(dto)
  }

  @GetMapping("/users/by-email/{email}")
  fun getUserByEmail(@PathVariable email: String): ResponseDTO<UserInfoDTO> {
    val result = userService.getByEmail(email)
      ?: throw LoggedError(CustomEntryNotFoundException("User not found for email=$email"))
    val dto = result.email?.let { UserInfoDTO(result.id, it) }
    return ResponseDTO.ok(dto)
  }

  @GetMapping("/users/by-name")
  fun getUserByName(
    @RequestParam("lastname") lastname: String,
    @RequestParam("firstname") firstname: String,
  ): ResponseDTO<UserInfoDTO> {
    val result = userService.getByName(firstname, lastname)
      ?: throw LoggedError(CustomEntryNotFoundException("User not found for name=$lastname $firstname"))
    val dto = result.email?.let { UserInfoDTO(result.id, it) }
    return ResponseDTO.ok(dto)
  }
}