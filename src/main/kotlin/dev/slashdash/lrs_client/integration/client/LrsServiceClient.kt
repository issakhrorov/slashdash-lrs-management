package dev.slashdash.lrs_client.integration.client

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.integration.dto.LrsClientInfoDTO
import dev.slashdash.lrs_client.integration.feignConfig.ServiceFeignConfig
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

@FeignClient(
  name = $$"${services.lrs.name}",
  url = $$"${services.lrs.url}",
  configuration = [ServiceFeignConfig::class],
)
interface LrsServiceClient {
  @GetMapping("/clients/active")
  fun getActiveClient(): ResponseDTO<LrsClientInfoDTO?>

  @GetMapping("/clients/by-key")
  fun getClientByKey(
    @RequestParam("clientKey") clientKey: String,
  ): ResponseDTO<LrsClientInfoDTO?>
}
