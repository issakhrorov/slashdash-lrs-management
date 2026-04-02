package dev.slashdash.lrs_client.config.exceptions

import jakarta.servlet.http.HttpServletResponse
import jakarta.servlet.http.HttpServletResponseWrapper

class StatusCaptureResponseWrapper(response: HttpServletResponse) :
  HttpServletResponseWrapper(response) {

  var httpStatus: Int = SC_OK

  override fun setStatus(sc: Int) {
    super.setStatus(sc)
    httpStatus = sc
  }

  override fun sendError(sc: Int) {
    super.sendError(sc)
    httpStatus = sc
  }

  override fun sendError(sc: Int, msg: String?) {
    super.sendError(sc, msg)
    httpStatus = sc
  }

}