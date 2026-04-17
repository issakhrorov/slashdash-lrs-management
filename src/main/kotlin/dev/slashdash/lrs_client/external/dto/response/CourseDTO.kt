package dev.slashdash.lrs_client.external.dto.response

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class CourseDTO(
  val id: Long,
  val xapiId: String
)