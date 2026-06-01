package dev.slashdash.lrs_client.service.courseStructure.block

import dev.slashdash.lrs_client.dto.block.ParseResponse
import dev.slashdash.lrs_client.domain.course.Course

interface ICourseModuleBlockService {
  fun replaceForCourse(course: Course, parseResponse: ParseResponse, isStoryline: Boolean = false)
  fun getParseResponseByCourse(courseId: Long): ParseResponse
}

