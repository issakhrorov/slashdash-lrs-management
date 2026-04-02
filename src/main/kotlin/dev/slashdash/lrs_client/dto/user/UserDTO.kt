package dev.slashdash.lrs_client.dto.user

data class UserActivateDTO(
  var user_id: Long,
)

data class UserDeactivateDTO(
  var user_id: Long,
)

data class UserInfoDTO(
  val id: Long,
  val email: String,
)