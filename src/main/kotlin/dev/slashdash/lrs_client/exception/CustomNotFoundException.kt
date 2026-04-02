package dev.slashdash.lrs_client.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(code = HttpStatus.NOT_FOUND)
class CustomNotFoundException(msg: String) : RuntimeException(msg)

