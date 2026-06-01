package dev.slashdash.lrs_client.service.enrollment

import dev.slashdash.lrs_client.dto.enrollment.EnrollmentResultDTO
import dev.slashdash.lrs_client.domain.enrollment.Enrollment
import java.util.UUID

interface IEnrollmentService {
  fun enroll(courseId: Long, userId: Long): EnrollmentResultDTO
  fun enrollBatch(courseId: Long, userIds: List<Long>): List<EnrollmentResultDTO>
  fun deactivate(courseId: Long, userId: Long)
  fun activate(courseId: Long, userId: Long)

  fun getAll(): List<Enrollment>
  fun getAllByCourse(courseId: Long): List<Enrollment>
  fun getAllByUser(userId: Long): List<Enrollment>
  fun getById(enrollmentId: Long): Enrollment
  fun getByUserAndCourse(userId: Long, courseId: Long): Enrollment?
  fun getByRegistrationUuid(registrationUuid: UUID): Enrollment?

  fun existsByUserAndCourse(userId: Long, courseId: Long): Boolean
  fun countByCourse(courseId: Long): Int
  fun countByUser(userId: Long): Int
}

