package dev.slashdash.lrs_client.exception

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

val logger: Logger = LoggerFactory.getLogger("LoggedExceptions")

fun LoggedError(ex: RuntimeException): RuntimeException {
  logger.error("Exception: {} message={}", ex.javaClass.simpleName, ex.message)
  return ex
}

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
class CustomBadRequestException(msg: String) : RuntimeException(msg)

@ResponseStatus(HttpStatus.CONFLICT)
class CustomConflictException(msg: String) : RuntimeException(msg)

@ResponseStatus(code = HttpStatus.NOT_FOUND)
class CustomEntryNotFoundException(msg: String) : RuntimeException(msg)

@ResponseStatus(code = HttpStatus.UNAUTHORIZED)
class InvalidJWTTokenException : RuntimeException("Expired or invalid JWT token!")

