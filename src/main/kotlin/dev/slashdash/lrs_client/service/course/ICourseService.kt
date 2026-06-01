package dev.slashdash.lrs_client.service.course

import dev.slashdash.lrs_client.dto.course.CourseCreateDTO
import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import org.springframework.web.multipart.MultipartFile

interface ICourseService {
  fun createAndImport(dto: CourseCreateDTO): Course
  fun createUpdate(dto: CourseCreateDTO): Course
  fun getById(courseId: Long): Course
  fun getByXapiId(xapiId: String): Course
  fun importTincan(
    course: Course, file: MultipartFile,
    indexFile: MultipartFile?,
    dataJsFile: MultipartFile?,
  ): Course
  fun updateWithXapiInfo(courseId: Long, modules: List<CourseModule>, xapiId: String)
  fun getByIdNullable(courseId: Long): Course?
}

