package dev.slashdash.lrs_client.external.service

import dev.slashdash.lrs_client.exception.CustomNotFoundException
import dev.slashdash.lrs_client.exception.LoggedError
import dev.slashdash.lrs_client.external.client.CourseStructureClient
import dev.slashdash.lrs_client.external.dto.request.CourseModuleDTO
import dev.slashdash.lrs_client.external.dto.response.CourseDTO
import org.springframework.stereotype.Service

@Service
class CourseService(
  val feignClient: CourseStructureClient
) {
  fun findById(id: Long): CourseDTO {
    return feignClient.getCourse(id).data
      ?: throw LoggedError(CustomNotFoundException("Course not found for id=$id"))
  }

  fun getCourseModules(id: Long): List<CourseModuleDTO>? {
    return feignClient.getCourseModules(id).data
  }
}