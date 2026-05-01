package dev.slashdash.lrs_client.dto.courseStructure

import dev.slashdash.lrs_client.model.courseStructure.CourseModule
import dev.slashdash.lrs_client.model.courseStructure.CourseModuleBlock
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
)

fun CourseModule.toDTO(): CourseModuleDTO = CourseModuleDTO(
  id = id,
  xapiId = xapiId,
  title = title,
  description = description,
  moduleOrder = moduleOrder,
  blockCount = blockCount,
  lessonPartsCount = lessonPartsCount,
  progressPerBlock = progressPerBlock,
)

