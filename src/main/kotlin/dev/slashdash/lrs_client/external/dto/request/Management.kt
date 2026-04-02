package dev.slashdash.lrs_client.external.dto.request

import java.math.BigDecimal
import java.util.UUID

data class EnrollmentDTO(
  val id: Long,
  val registrationUuid: UUID,
  val courseId: Long
)

data class EnrollmentWithStructureDTO(
  val id: Long,
  val registrationUuid: UUID,
  val courseId: Long,
  val modules: List<CourseModuleDTO>
)

data class CourseModuleDTO(
  val id: Long?,
  val xapiId: String,
  val title: String,
  val description: String?,
  val moduleOrder: Int,
  val blockCount: Int,
  val lessonPartsCount: Int,
  val progressPerBlock: BigDecimal,
)