package dev.slashdash.lrs_client.external.service

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.integration.client.LrsServiceClient
import dev.slashdash.lrs_client.integration.dto.LrsClientInfoDTO
import dev.slashdash.lrs_client.integration.service.LrsService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

class CourseServiceLocalAdapterTest {
  private val client = mock(LrsServiceClient::class.java)
  private val service = LrsService(client)

  @Test
  fun `getActiveClient returns response data`() {
    `when`(client.getActiveClient()).thenReturn(
      ResponseDTO.ok(LrsClientInfoDTO("client-id", "client-key", true))
    )

    val dto = service.getActiveClient()

    assertThat(dto?.id).isEqualTo("client-id")
    assertThat(dto?.clientKey).isEqualTo("client-key")
    assertThat(dto?.active).isTrue()
  }

  @Test
  fun `getClientByKey returns response data`() {
    `when`(client.getClientByKey("client-key")).thenReturn(
      ResponseDTO.ok(LrsClientInfoDTO("client-id", "client-key", false))
    )

    val dto = service.getClientByKey("client-key")

    assertThat(dto?.id).isEqualTo("client-id")
    assertThat(dto?.active).isFalse()
  }
}
