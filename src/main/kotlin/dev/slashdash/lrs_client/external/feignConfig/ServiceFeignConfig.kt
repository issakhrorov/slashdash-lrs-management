package dev.slashdash.lrs_client.external.feignConfig

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import feign.codec.ErrorDecoder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ServiceFeignConfig {
  private val objectMapper: ObjectMapper = jacksonObjectMapper()

  @Bean
  fun errorDecoder(): ErrorDecoder {
    return FeignClientErrorDecoder(objectMapper)
  }
}
