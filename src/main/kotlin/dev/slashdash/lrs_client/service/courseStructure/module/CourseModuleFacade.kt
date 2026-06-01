package dev.slashdash.lrs_client.service.courseStructure.module

import dev.slashdash.lrs_client.infrastructure.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.infrastructure.exception.LoggedError
import dev.slashdash.lrs_client.repo.course.CourseRepo
import dev.slashdash.lrs_client.service.courseStructure.TincanParserService
import org.springframework.stereotype.Service
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class CourseModuleFacade(
  private val parserService: TincanParserService,
  private val courseModuleService: ICourseModuleService,
  private val courseRepo: CourseRepo,
) {
  fun initializeXapiCourseStructureCreateOnImport(courseDestDir: File, courseId: Long) {
    // Parse Tincan
    val xapiInfo = parserService.extractModuleInfo(courseDestDir)

    // Update course with XAPI info
    val course = courseRepo.findById(courseId).orElseThrow {
      LoggedError(CustomEntryNotFoundException("Course $courseId not found"))
    }
    course.progressPerModuleInPercent = if (xapiInfo.modules.isEmpty()) {
      BigDecimal.ZERO
    } else {
      BigDecimal(100).divide(BigDecimal(xapiInfo.modules.size), 2, RoundingMode.HALF_UP)
    }
    course.modulesCount = xapiInfo.modules.size
    course.xapiId = xapiInfo.xapiCourseId
    courseRepo.save(course)

    // Create XAPI course modules (course structure)
    courseModuleService.create(xapiInfo.modules, course)
  }
}

