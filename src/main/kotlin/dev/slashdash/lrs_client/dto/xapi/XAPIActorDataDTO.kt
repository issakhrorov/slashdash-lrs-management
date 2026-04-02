package dev.slashdash.lrs_client.dto.xapi

data class XAPIActorDataDTO(
  val objectType: String = "Agent",
  val name: String,
  val mbox: String,
)

