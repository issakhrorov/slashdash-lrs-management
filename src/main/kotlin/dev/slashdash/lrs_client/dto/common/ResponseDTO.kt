package dev.slashdash.lrs_client.dto.common

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude


@JsonInclude(JsonInclude.Include.NON_NULL)
data class ResponseDTO<T>(
  var success: Boolean,
  val error: ResponseErrorDTO? = null,
  val data: T? = null,
) {
  companion object {
    fun <T> ok(data: T? = null): ResponseDTO<T> = ResponseDTO(success = true, data = data)
    fun <T> fail(
      code: String,
      message: String,
      details: Map<String, Any?>? = null,
    ): ResponseDTO<T> = ResponseDTO(
      success = false,
      error = ResponseErrorDTO(code = code, message = message, details = details)
    )
  }
}

data class ResponseErrorDTO(
  val code: String,
  val message: String,
  @JsonIgnore
  val details: Map<String, Any?>? = null,
)

