package dev.slashdash.lrs_client.controller.rest.course

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.dto.course.CourseCreateDTO
import dev.slashdash.lrs_client.dto.course.CourseInfoDTO
import dev.slashdash.lrs_client.service.course.ICourseService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping($$"/${api.path:project/api/v1}/courses")
class CourseImportController(
  private val courseService: ICourseService,
) {
  @PostMapping("/import")
  fun importCourse(
    @RequestParam("course_id") courseId: Long,
    @RequestParam("file") file: MultipartFile,
    @RequestParam("index_file", required = false) indexFile: MultipartFile?,
  ): ResponseDTO<CourseInfoDTO> {
    val course = courseService.createAndImport(CourseCreateDTO(courseId, file, indexFile))
    return ResponseDTO.ok(CourseInfoDTO().toDTO(course))
  }
}
