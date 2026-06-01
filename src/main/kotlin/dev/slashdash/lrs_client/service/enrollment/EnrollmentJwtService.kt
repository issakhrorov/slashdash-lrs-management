package dev.slashdash.lrs_client.service.enrollment

import dev.slashdash.lrs_client.infrastructure.exception.CustomConflictException
import dev.slashdash.lrs_client.infrastructure.exception.LoggedError
import dev.slashdash.lrs_client.integration.service.LrsService
import dev.slashdash.lrs_client.domain.enrollment.Enrollment
import dev.slashdash.lrs_client.repo.enrollment.EnrollmentRepo
import dev.slashdash.lrs_client.infrastructure.security.JwtService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class EnrollmentJwtService(
  private val enrollmentRepo: EnrollmentRepo,
  private val lrsService: LrsService,
  private val jwtService: JwtService,
  @Value($$"${lrs.name:}") private val configuredClientKey: String,
) {

  fun generateToken(enrollment: Enrollment): String {
    val registrationUuid = enrollment.registrationUuid
    val clientKey = resolveClientKey()
    return jwtService.generateEnrollmentToken(
      registrationUuid = registrationUuid,
      userId = enrollment.user.id,
      clientKey = clientKey,
    )
  }

  @Transactional
  fun assignTokenIfMissing(enrollment: Enrollment): Enrollment {
    if (enrollment.jwt.isNotBlank()) return enrollment
    enrollment.jwt = generateToken(enrollment)
    return enrollmentRepo.save(enrollment)
  }

  fun resolveClientKey(): String {
    val configured = configuredClientKey.trim()
    if (configured.isNotBlank()) {
      val fromConfig = lrsService.getClientByKey(configured)
      if (fromConfig != null && fromConfig.active) {
        return configured
      }
    }

    return lrsService.getActiveClient()?.clientKey
      ?: throw LoggedError(CustomConflictException("No active LRS client available to issue enrollment xAPI JWT"))
  }
}
