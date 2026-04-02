package dev.slashdash.lrs_client.external.client

import dev.slashdash.lrs_client.external.dto.request.EnrollmentDTO
import dev.slashdash.lrs_client.external.dto.request.EnrollmentWithStructureDTO
import dev.slashdash.lrs_client.external.feignConfig.ServiceFeignConfig
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody

@FeignClient(
  name = $$"${services.progress.name}",
  url = $$"${services.progress.host}",
  path = $$"${services.progress.path}",
  configuration = [ServiceFeignConfig::class],
)
interface ProgressServiceClient {
  @PostMapping("/new-enrollment")
  fun newEnrollment(
    @RequestBody dto: EnrollmentWithStructureDTO,
  )
}
