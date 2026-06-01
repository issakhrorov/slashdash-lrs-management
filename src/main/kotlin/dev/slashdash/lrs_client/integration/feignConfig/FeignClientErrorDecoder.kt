package dev.slashdash.lrs_client.integration.feignConfig

import com.fasterxml.jackson.databind.ObjectMapper
import feign.Response
import feign.codec.ErrorDecoder
import org.springframework.http.HttpStatus
import org.springframework.web.ErrorResponse
import org.springframework.web.server.ResponseStatusException

class FeignClientErrorDecoder(
  private val objectMapper: ObjectMapper
) : ErrorDecoder {
  override fun decode(methodKey: String, response: Response): Exception {
    val body = response.body()?.asInputStream()?.readBytes()
      ?.toString(Charsets.UTF_8)

    val status = HttpStatus.valueOf(response.status())

    return try {

      val error = objectMapper.readValue(body, ErrorResponse::class.java)

      ResponseStatusException(
        status,
        objectMapper.writeValueAsString(error)
      )

    } catch (_: Exception) {

      ResponseStatusException(
        status,
        body ?: "Unknown downstream error"
      )
    }
  }
}