package dev.slashdash.lrs_client.integration.dto.request

import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import java.math.BigDecimal

data class CourseModuleDTO(
  val id: Long?,
  val xapiId: String,
  val title: String,
  val description: String?,
  val moduleOrder: Int,
  val blockCount: Int,
  val lessonPartsCount: Int,
  val progressPerBlock: BigDecimal,
) {
  companion object {
    fun fromDomain(domain: CourseModule): CourseModuleDTO {
      return CourseModuleDTO(
        id = domain.id,
        xapiId = domain.xapiId,
        title = domain.title,
        description = domain.description,
        moduleOrder = domain.moduleOrder,
        blockCount = domain.blockCount,
        lessonPartsCount = domain.lessonPartsCount,
        progressPerBlock = domain.progressPerBlock
      )
    }
  }
}