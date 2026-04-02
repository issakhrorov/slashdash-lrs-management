package dev.slashdash.lrs_client.dto.admin

data class CreateLrsClientRequest(
  val name: String,
)

data class CreateLrsClientResponse(
  val id: String,
  val name: String,
  val key: String,
  val secret: String,
)
