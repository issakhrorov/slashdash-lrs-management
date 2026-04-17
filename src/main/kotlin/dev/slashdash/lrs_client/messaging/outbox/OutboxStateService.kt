package dev.slashdash.lrs_client.messaging.outbox

import java.time.Instant
import java.time.temporal.ChronoUnit
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class OutboxStateService(
  private val outboxEventRepo: OutboxEventRepo,
  @Value($$"${app.outbox.in-flight-timeout-seconds:30}")
  private val inFlightTimeoutSeconds: Long,
  @Value($$"${app.outbox.retry.initial-delay-seconds:5}")
  private val retryInitialDelaySeconds: Long,
  @Value($$"${app.outbox.retry.max-delay-seconds:300}")
  private val retryMaxDelaySeconds: Long,
) {
  @Transactional
  fun claimReadyEvents(limit: Int): List<OutboxEvent> {
    val now = Instant.now()
    val readyEvents = outboxEventRepo
      .findReadyForPublish(listOf(OutboxStatus.PENDING, OutboxStatus.FAILED, OutboxStatus.IN_FLIGHT), now)
      .take(limit)

    readyEvents.forEach { event ->
      event.status = OutboxStatus.IN_FLIGHT
      event.attempts += 1
      event.lastError = null
      event.nextAttemptAt = now.plus(inFlightTimeoutSeconds, ChronoUnit.SECONDS)
    }
    return readyEvents
  }

  @Transactional
  fun markSent(id: Long) {
    val event = outboxEventRepo.findById(id).orElseThrow()
    event.status = OutboxStatus.SENT
    event.sentAt = Instant.now()
    event.lastError = null
  }

  @Transactional
  fun markFailed(id: Long, ex: Exception) {
    val event = outboxEventRepo.findById(id).orElseThrow()
    event.status = OutboxStatus.FAILED
    event.lastError = ex.message?.take(4000)
    event.nextAttemptAt = Instant.now().plus(computeRetryDelaySeconds(event.attempts), ChronoUnit.SECONDS)
  }

  private fun computeRetryDelaySeconds(attempt: Int): Long {
    val retryAttempt = (attempt - 1).coerceAtLeast(0)
    val growthFactor = 1L shl retryAttempt.coerceAtMost(10)
    return (retryInitialDelaySeconds * growthFactor).coerceAtMost(retryMaxDelaySeconds)
  }
}
