package dev.slashdash.lrs_client.infrastructure.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import dev.slashdash.lrs_client.infrastructure.config.lrs.LrsJwtProperties
import dev.slashdash.lrs_client.infrastructure.config.lrs.LrsXapiProperties
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.Date
import java.util.UUID

@Service
class JwtService(
  private val jwtProperties: LrsJwtProperties,
  private val lrsXapiProperties: LrsXapiProperties,
) {
  fun generateEnrollmentToken(
    registrationUuid: UUID,
    userId: Long,
    clientKey: String,
  ): String {
    val now = Instant.now()
    val expires = now.plusSeconds(lrsXapiProperties.enrollmentTokenSeconds)

    return JWT.create()
      .withIssuer(jwtProperties.issuer)
      .withSubject("enrollment:$userId")
      .withClaim("role", ROLE_XAPI_ENROLLMENT)
      .withClaim("registration_uuid", registrationUuid.toString())
      .withClaim("user_id", userId)
      .withClaim("client_key", clientKey)
      .withIssuedAt(Date.from(now))
      .withExpiresAt(Date.from(expires))
      .sign(Algorithm.HMAC256(jwtProperties.secret))
  }

  companion object {
    private const val ROLE_XAPI_ENROLLMENT = "XAPI_ENROLLMENT"
  }
}

