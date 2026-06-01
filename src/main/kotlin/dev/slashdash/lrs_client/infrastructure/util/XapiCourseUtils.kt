package dev.slashdash.lrs_client.infrastructure.util

import com.fasterxml.jackson.databind.ObjectMapper
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentResultDTO
import dev.slashdash.lrs_client.dto.enrollment.UserCourseEnrollXapiInfoDTO
import dev.slashdash.lrs_client.dto.xapi.XAPIActorDataDTO
import dev.slashdash.lrs_client.domain.user.User
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class XapiCourseUtils(
  @Value($$"${services.lrs.host}") private val lrsHost: String,
  private val objectMapper: ObjectMapper,
) {
  fun getXapiCourseUrl(
    user: User,
    courseXapiId: String,
    registrationId: String,
    enrollmentJwt: String,
    activeModuleId: String?,
  ): EnrollmentResultDTO {
    val actor = XAPIActorDataDTO(
      objectType = "Agent",
      name = listOfNotNull(user.firstname, user.lastname)
        .joinToString(" ")
        .trim()
        .ifBlank { "User ${user.id}" },
      mbox = "mailto:${user.email ?: "user_${user.id}@placeholder.local"}"
    )

    val jsonString = objectMapper.writeValueAsString(actor)
    val endpoint = "$lrsHost/xapi/"
    val auth = "Bearer $enrollmentJwt"
    val activityId = activeModuleId?.takeIf { it.isNotBlank() } ?: courseXapiId

    val query = buildString {
      append("endpoint=").append(encodeQueryValue(endpoint))
      append("&auth=").append(encodeQueryValue(auth))
      append("&actor=").append(encodeQueryValue(jsonString))
      append("&registration=").append(encodeQueryValue(registrationId))
      append("&activity_id=").append(encodeQueryValue(activityId))
    }

    return EnrollmentResultDTO(
      user.id,
      UserCourseEnrollXapiInfoDTO(
        endpoint = endpoint,
        auth = auth,
        registration = registrationId,
        actor = actor,
        activity_id = activityId,
        full_query = query,
      )
    )
  }

  private fun encodeQueryValue(value: String): String {
    return URLEncoder.encode(value, StandardCharsets.UTF_8.toString())
      .replace("+", "%20")
  }
}
