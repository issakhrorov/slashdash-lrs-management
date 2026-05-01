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

data class CourseModuleBlockDTO(
  val id: Long?,
  val courseId: Long,
  val moduleId: Long?,
  val blockOrder: Int,
  val blockId: String?,
  val family: String?,
  val variant: String?,
  val type: String?,
)

fun CourseModuleBlock.toDTO(): CourseModuleBlockDTO = CourseModuleBlockDTO(
  id = id,
  courseId = course.id,
  moduleId = module.id,
  blockOrder = blockOrder,
  blockId = blockId,
  family = family,
  variant = variant,
  type = type,
)

