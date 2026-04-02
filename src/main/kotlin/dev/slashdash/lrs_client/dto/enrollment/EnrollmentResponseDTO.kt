package dev.slashdash.lrs_client.dto.enrollment

import dev.slashdash.lrs_client.dto.xapi.XAPIActorDataDTO

data class EnrollmentBatchResponseDTO(
  val course_id: Long,
  val result: List<EnrollmentResultDTO>
)

data class EnrollmentResultDTO(
  val user_id: Long,
  val xapi_query: UserCourseEnrollXapiInfoDTO,
)

data class UserCourseEnrollXapiInfoDTO(
  val endpoint: String,
  val auth: String,
  val actor: XAPIActorDataDTO,
  val registration: String,
  val activity_id: String,
  val full_query: String,
)

