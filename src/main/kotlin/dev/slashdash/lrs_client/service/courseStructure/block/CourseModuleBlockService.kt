package dev.slashdash.lrs_client.service.courseStructure.block

import dev.slashdash.lrs_client.infrastructure.constant.XapiConstants.BLOCK_TYPE_CONTINUE
import dev.slashdash.lrs_client.infrastructure.constant.XapiConstants.BLOCK_TYPE_SLIDE
import dev.slashdash.lrs_client.infrastructure.constant.XapiConstants.BLOCK_TYPE_STORYLINE
import dev.slashdash.lrs_client.dto.block.BlockDto
import dev.slashdash.lrs_client.dto.block.LessonDto
import dev.slashdash.lrs_client.dto.block.ParseResponse
import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import dev.slashdash.lrs_client.domain.courseStructure.CourseModuleBlock
import dev.slashdash.lrs_client.repo.courseStructure.CourseModuleBlockRepo
import dev.slashdash.lrs_client.repo.courseStructure.CourseModuleRepo
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode

@Service
@Transactional
class CourseModuleBlockService(
  private val moduleRepo: CourseModuleRepo,
  private val blockRepo: CourseModuleBlockRepo,
) : ICourseModuleBlockService {

  override fun replaceForCourse(course: Course, parseResponse: ParseResponse, isStoryline: Boolean) {
    blockRepo.deleteAllByCourseId(course.id)
    val existingModules = moduleRepo.findAllByCourseIdOrderByModuleOrderAsc(course.id)
    val modulesByNormalizedXapiId = existingModules
      .mapNotNull { module ->
        val normalized = normalizeModuleObjectId(module.xapiId)
        if (normalized.isBlank()) {
          null
        } else {
          normalized to module
        }
      }
      .toMap()
      .toMutableMap()

    val modulesToSave = parseResponse.lessons.mapIndexed { index, dto ->
      val lessonPartsCount = dto.blocks.count {
        if (isStoryline) {
          it.family.equals(BLOCK_TYPE_STORYLINE, ignoreCase = true) &&
                  it.variant.equals(BLOCK_TYPE_SLIDE, ignoreCase = true)
        }

        it.family.equals(BLOCK_TYPE_CONTINUE, ignoreCase = true) &&
                it.variant.equals(BLOCK_TYPE_CONTINUE, ignoreCase = true)
      }
      val normalizedLessonId = normalizeModuleObjectId(dto.lessonId ?: "")
      val module = when {
        normalizedLessonId.isNotBlank() -> modulesByNormalizedXapiId[normalizedLessonId]
        else -> existingModules.getOrNull(index)
      } ?: CourseModule().apply {
        this.course = course
      }

      module.apply {
        this.course = course
        if (!dto.lessonId.isNullOrBlank()) {
          this.xapiId = dto.lessonId
        }
        if (!dto.title.isNullOrBlank()) {
          this.title = dto.title
        }
        this.moduleOrder = index + 1
        this.blockCount = dto.blockCount
        this.lessonPartsCount = lessonPartsCount
        this.progressPerBlock = if (lessonPartsCount > 1) {
          BigDecimal(100).divide(BigDecimal(lessonPartsCount), 2, RoundingMode.HALF_UP)
        } else {
          BigDecimal(100)
        }
      }
    }

    if (modulesToSave.isEmpty()) {
      return
    }

    val savedModules = moduleRepo.saveAll(modulesToSave)
    val moduleByOrder = savedModules.associateBy { it.moduleOrder }
    val moduleByNormalizedXapiId = savedModules
      .mapNotNull { module ->
        val normalized = normalizeModuleObjectId(module.xapiId)
        if (normalized.isBlank()) {
          null
        } else {
          normalized to module
        }
      }
      .toMap()
    val blocksToSave = mutableListOf<CourseModuleBlock>()

    parseResponse.lessons.forEachIndexed { lessonIndex, lessonDto ->
      val normalizedLessonId = normalizeModuleObjectId(lessonDto.lessonId ?: "")
      val module = if (normalizedLessonId.isNotBlank()) {
        moduleByNormalizedXapiId[normalizedLessonId]
      } else {
        moduleByOrder[lessonIndex + 1]
      } ?: return@forEachIndexed

      lessonDto.blocks.forEach { blockDto ->
        blocksToSave += blockDto.toEntity(course = course, module = module)
      }
    }

    if (blocksToSave.isNotEmpty()) {
      blockRepo.saveAll(blocksToSave)
    }
  }

  override fun getParseResponseByCourse(courseId: Long): ParseResponse {
    val modules = moduleRepo.findAllByCourseIdOrderByModuleOrderAsc(courseId)
    if (modules.isEmpty()) {
      return ParseResponse(emptyList())
    }

    val blocksByModuleId = blockRepo.findAllByCourseIdOrderByModuleModuleOrderAscBlockOrderAsc(courseId)
      .groupBy { it.module.id }

    val lessonDtos = modules.map { module ->
      val blocks = blocksByModuleId[module.id].orEmpty().map { block ->
        BlockDto(
          index = block.blockOrder,
          id = block.blockId,
          family = block.family,
          variant = block.variant,
          type = block.type
        )
      }

      LessonDto(
        lessonId = normalizeModuleObjectId(module.xapiId).ifBlank { module.xapiId },
        title = module.title,
        blockCount = module.blockCount,
        blocks = blocks
      )
    }

    return ParseResponse(lessonDtos)
  }

  private fun BlockDto.toEntity(course: Course, module: CourseModule): CourseModuleBlock {
    return CourseModuleBlock().apply {
      this.course = course
      this.module = module
      this.blockOrder = this@toEntity.index
      this.blockId = this@toEntity.id
      this.family = this@toEntity.family
      this.variant = this@toEntity.variant
      this.type = this@toEntity.type
    }
  }

  private fun normalizeModuleObjectId(value: String): String {
    val cleaned = value.trim()
      .substringBefore("?")
      .removeSuffix("/")
    if (cleaned.isBlank()) return ""

    val lessonScoped = when {
      cleaned.contains("/lessons/") -> cleaned.substringAfter("/lessons/")
      cleaned.contains("index.html#/lessons/") -> cleaned.substringAfter("index.html#/lessons/")
      else -> null
    }?.substringBefore("/")
      ?.substringBefore("#")
      ?.trim()

    if (!lessonScoped.isNullOrBlank()) return lessonScoped

    return cleaned.substringAfterLast("/")
      .substringBefore("#")
      .trim()
  }
}

