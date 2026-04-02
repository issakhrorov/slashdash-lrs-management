package dev.slashdash.lrs_client.external.service

import dev.slashdash.lrs_client.external.client.LrsServiceClient
import dev.slashdash.lrs_client.external.dto.LrsClientInfoDTO
import org.springframework.stereotype.Service

@Service
class LrsService(
  private val client: LrsServiceClient,
) {
  fun getActiveClient(): LrsClientInfoDTO? =
    client.getActiveClient().data

  fun getClientByKey(clientKey: String): LrsClientInfoDTO? =
    client.getClientByKey(clientKey).data
}
