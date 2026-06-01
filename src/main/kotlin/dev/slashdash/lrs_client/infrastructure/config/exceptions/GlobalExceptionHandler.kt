package dev.slashdash.lrs_client.infrastructure.config.exceptions

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.infrastructure.exception.logger
import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class GlobalExceptionHandler {

  @ExceptionHandler(Exception::class)
  fun handleAllExceptions(ex: Exception, request: HttpServletRequest): ResponseEntity<Any> {
    val resolvedStatus = resolveStatus(ex)
    logger.error("ERROR during request: ${request.method} ${request.requestURI} -> ${ex.message}", ex)

    if (request.requestURI.startsWith("/xapi")) {
      val message = if (ex is ResponseStatusException) ex.reason else ex.message
      return ResponseEntity.status(resolvedStatus).body(
        mapOf(
          "error" to (message ?: "Unexpected error"),
          "status" to resolvedStatus.value(),
        )
      )
    }

    val errorCode = if (resolvedStatus == HttpStatus.BAD_REQUEST) "VALIDATION_ERROR" else resolvedStatus.name

    val body = ResponseDTO.fail<Map<String, Any?>>(
      code = errorCode,
      message = ex.message ?: "Unexpected error",
    )

    return ResponseEntity.status(resolvedStatus).body(body)
  }

  private fun resolveStatus(ex: Exception): HttpStatus {
    if (ex is ResponseStatusException) {
      return HttpStatus.valueOf(ex.statusCode.value())
    }
    if (ex is HttpRequestMethodNotSupportedException) {
      return HttpStatus.METHOD_NOT_ALLOWED
    }
    if (ex is NoResourceFoundException) {
      return HttpStatus.NOT_FOUND
    }
    if (ex is MissingServletRequestParameterException) {
      return HttpStatus.BAD_REQUEST
    }

    val responseStatus = AnnotatedElementUtils.findMergedAnnotation(ex.javaClass, ResponseStatus::class.java)
    return responseStatus?.code?.takeIf { it != HttpStatus.INTERNAL_SERVER_ERROR }
      ?: responseStatus?.value?.takeIf { it != HttpStatus.INTERNAL_SERVER_ERROR }
      ?: HttpStatus.INTERNAL_SERVER_ERROR
  }
}
