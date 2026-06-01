package dev.slashdash.lrs_client.dto.enrollment

import dev.slashdash.lrs_client.domain.enrollment.Enrollment

data class EnrollmentCreateDTO(
  var course_id: Long,
  var user_id: Long,
)

data class EnrollmentBatchCreateDTO(
  var course_id: Long,
  var user_ids: List<Long>,
)

class EnrollmentInfoDTO(enrollment: Enrollment) {
  val id: Long = enrollment.id
  val courseId: Long = enrollment.courseId
  val userId: Long = enrollment.user.id
  val userEmail: String = enrollment.user.email ?: ""
  val registrationUuid = enrollment.registrationUuid
}

data class EnrollmentDeactivateDTO(
  var course_id: Long,
  var user_id: Long,
)

data class EnrollmentActivateDTO(
  var course_id: Long,
  var user_id: Long,
)
