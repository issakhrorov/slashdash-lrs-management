package dev.slashdash.lrs_client.external.client

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.external.dto.request.CourseModuleDTO
import dev.slashdash.lrs_client.external.dto.response.CourseDTO
import dev.slashdash.lrs_client.external.feignConfig.ServiceFeignConfig
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
  name = $$"${services.course-import.name}",
  url = $$"${services.course-import.host}",
  path = $$"${services.course-import.path}",
  configuration = [ServiceFeignConfig::class],
)
interface CourseStructureClient {
  @GetMapping("/courses/{id}")
  fun getCourse(@PathVariable id: Long): ResponseDTO<CourseDTO>

  @GetMapping("/courses/{id}/modules")
  fun getCourseModules(@PathVariable id: Long): ResponseDTO<List<CourseModuleDTO>>
}
