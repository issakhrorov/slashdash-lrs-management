package dev.slashdash.lrs_client.service.course

import dev.slashdash.lrs_client.infrastructure.constant.XapiConstants.BLOCK_TYPE_SLIDE
import dev.slashdash.lrs_client.infrastructure.constant.XapiConstants.BLOCK_TYPE_STORYLINE
import dev.slashdash.lrs_client.dto.block.BlockDto
import dev.slashdash.lrs_client.dto.block.LessonDto
import dev.slashdash.lrs_client.dto.block.ParseResponse
import dev.slashdash.lrs_client.dto.course.CourseCreateDTO
import dev.slashdash.lrs_client.infrastructure.exception.CustomBadRequestException
import dev.slashdash.lrs_client.infrastructure.exception.CustomConflictException
import dev.slashdash.lrs_client.infrastructure.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.infrastructure.exception.LoggedError
import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import dev.slashdash.lrs_client.repo.course.CourseRepo
import dev.slashdash.lrs_client.service.courseStructure.block.ICourseModuleBlockService
import dev.slashdash.lrs_client.service.courseStructure.module.CourseModuleFacade
import dev.slashdash.lrs_client.service.parser.BlockParserService
import dev.slashdash.lrs_client.service.parser.StorylineParserService
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

@Service
@Transactional
class CourseService(
  private val mainRepo: CourseRepo,
  private val courseModuleFacade: CourseModuleFacade,
  private val courseLessonService: ICourseModuleBlockService,
  @Value("\${slash.articulate.root.folder}")
  private val articulateRootFolder: String,
  private val blockParserService: BlockParserService,
  private val storylineParserService: StorylineParserService,
) : ICourseService {

  override fun createAndImport(dto: CourseCreateDTO): Course {
    val course = createUpdate(dto)
    val tincanFile = dto.file
    val indexFile = dto.index_file
    val dataJsFile = dto.data_js_file

    val importedCourse = importTincan(course, tincanFile, indexFile, dataJsFile)

    indexFile
      ?.takeIf { !it.isEmpty }
      ?.let {
        val parseResponse = blockParserService.parseIndexHtmlBlocks(it)
        courseLessonService.replaceForCourse(importedCourse, parseResponse)
      }

    dataJsFile
      ?.takeIf { !it.isEmpty }
      ?.let {
        val parseResponse = storylineParserService.parseStoryline(it)
        val lessonDTOs = parseResponse.map { slide ->
          LessonDto(
            lessonId = slide.slideId,
            title = slide.slideTitle,
            blockCount = slide.layerCount,
            blocks = slide.layers.mapIndexed { index, layer ->
              BlockDto(
                id = layer.layerId,
                index = index + 1,
                family = BLOCK_TYPE_STORYLINE,
                variant = BLOCK_TYPE_SLIDE,
                type = BLOCK_TYPE_SLIDE,
              )
            }
          )
        }

        courseLessonService.replaceForCourse(importedCourse, ParseResponse(lessonDTOs), true)
      }

    return importedCourse
  }

  override fun createUpdate(dto: CourseCreateDTO): Course {
    val existingEntity = getByIdNullable(dto.id)
    if (existingEntity != null) {
      throw LoggedError(CustomConflictException("Course with id ${dto.id} already imported"))
    }

    val entity = Course()
    entity.id = dto.id
    entity.file = dto.file.originalFilename ?: entity.file
    entity.indexFile = dto.index_file?.originalFilename ?: entity.indexFile
    return mainRepo.save(entity)
  }

  override fun getById(courseId: Long): Course {
    return mainRepo.findById(courseId).orElseThrow {
      LoggedError(CustomEntryNotFoundException("Course $courseId not found"))
    }
  }

  override fun getByXapiId(xapiId: String): Course {
    return mainRepo.findFirstByXapiId(xapiId)
      ?: throw LoggedError(CustomEntryNotFoundException("Course $xapiId not found"))
  }

  override fun getByIdNullable(courseId: Long): Course? = mainRepo.findByIdOrNull(courseId)

  override fun importTincan(
    course: Course,
    file: MultipartFile,
    indexFile: MultipartFile?,
    dataJsFile: MultipartFile?,
  ): Course {
    val courseId = course.id
    if (file.isEmpty) {
      throw LoggedError(CustomBadRequestException("Uploaded file is empty"))
    }
    if (file.originalFilename?.lowercase() != "tincan.xml") {
      throw LoggedError(CustomBadRequestException("Only tincan.xml is supported"))
    }

    val courseDir = Path.of(articulateRootFolder, courseId.toString())
    Files.createDirectories(courseDir)
    val tincanPath = courseDir.resolve("tincan.xml")
    file.inputStream.use { input ->
      Files.copy(input, tincanPath, StandardCopyOption.REPLACE_EXISTING)
    }

    courseModuleFacade.initializeXapiCourseStructureCreateOnImport(courseDir.toFile(), courseId)
    val savedCourse = getById(courseId)
    savedCourse.file = tincanPath.toString()

    indexFile?.let {
      val indexPath = courseDir.resolve("index.html")
      it.inputStream.use { input ->
        Files.copy(input, indexPath, StandardCopyOption.REPLACE_EXISTING)
      }

      savedCourse.indexFile = indexPath.toString()
    }


    dataJsFile?.let {
      val dataJsPath = courseDir.resolve("data.js")
      it.inputStream.use { input ->
        Files.copy(input, dataJsPath, StandardCopyOption.REPLACE_EXISTING)
      }

      savedCourse.dataJsFile = dataJsPath.toString()
    }

    return mainRepo.save(savedCourse)
  }

  override fun updateWithXapiInfo(courseId: Long, modules: List<CourseModule>, xapiId: String) {
    val entity = getById(courseId)
    entity.progressPerModuleInPercent = if (modules.isEmpty()) {
      BigDecimal.ZERO
    } else {
      BigDecimal(100).divide(BigDecimal(modules.size), 2, RoundingMode.HALF_UP)
    }
    entity.modulesCount = modules.size
    entity.xapiId = xapiId
    mainRepo.save(entity)
  }
}

