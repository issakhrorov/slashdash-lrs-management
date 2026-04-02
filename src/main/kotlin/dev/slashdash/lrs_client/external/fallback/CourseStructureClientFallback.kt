package dev.slashdash.lrs_client.external.fallback

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.external.client.CourseStructureClient
import dev.slashdash.lrs_client.external.dto.request.CourseModuleDTO
import dev.slashdash.lrs_client.external.dto.response.CourseDTO
import org.springframework.stereotype.Component

@Component
class CourseStructureClientFallback: CourseStructureClient {
  override fun getCourse(id: Long): ResponseDTO<CourseDTO> {
    throw RuntimeException("Course service unavailable")
  }

  override fun getCourseModules(id: Long): ResponseDTO<List<CourseModuleDTO>> {
    throw RuntimeException("Course service unavailable")
  }
}