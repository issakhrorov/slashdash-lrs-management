package dev.slashdash.lrs_client.integration.feignConfig

import com.fasterxml.jackson.databind.ObjectMapper
import feign.codec.ErrorDecoder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ServiceFeignConfig(
  private val objectMapper: ObjectMapper,
) {
  @Bean
  fun errorDecoder(): ErrorDecoder {
    return FeignClientErrorDecoder(objectMapper)
  }
}
