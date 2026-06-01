package dev.slashdash.lrs_client.service.courseStructure.module

import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule

interface ICourseModuleService {
  fun create(entities: List<CourseModule>, course: Course)
  fun getAllByCourse(courseId: Long): List<CourseModule>
}

