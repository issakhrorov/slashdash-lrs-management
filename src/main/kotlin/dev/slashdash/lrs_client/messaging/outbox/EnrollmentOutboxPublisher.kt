package dev.slashdash.lrs_client.messaging.outbox

import com.fasterxml.jackson.databind.ObjectMapper
import dev.slashdash.lrs_client.messaging.data.EnrollmentCreatedEvent
import dev.slashdash.lrs_client.messaging.data.EnrollmentCreatedMessaging
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit
import org.slf4j.LoggerFactory
import org.springframework.amqp.rabbit.connection.CorrelationData
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service

@Service
class EnrollmentOutboxPublisher(
  private val outboxEventRepo: OutboxEventRepo,
  private val rabbitTemplate: RabbitTemplate,
  private val objectMapper: ObjectMapper,
  private val outboxStateService: OutboxStateService,
  private val outboxMetrics: OutboxMetrics,
  @Value($$"${app.outbox.confirm-timeout-seconds:5}")
  private val confirmTimeoutSeconds: Long,
) {
  @Scheduled(fixedDelayString = $$"${app.outbox.publisher-fixed-delay-ms:1000}")
  fun publishReadyEvents() {
    val readyEvents = outboxStateService.claimReadyEvents(limit = 50)
    readyEvents.forEach { event ->
      try {
        val payload = when (event.payloadType) {
          EnrollmentCreatedMessaging.PAYLOAD_TYPE ->
            objectMapper.readValue(event.payloadJson, EnrollmentCreatedEvent::class.java)
          else -> error("Unsupported outbox payload type: ${event.payloadType}")
        }
        val eventId = event.id ?: error("Outbox event id must not be null before publish")
        val correlationData = CorrelationData(eventId.toString())

        rabbitTemplate.convertAndSend(event.exchange, event.routingKey, payload, correlationData)

        val confirm = correlationData.future.get(confirmTimeoutSeconds, TimeUnit.SECONDS)
        if (!confirm.ack()) {
          error("RabbitMQ nack for outbox event id=$eventId reason=${confirm.reason() ?: "unknown"}")
        }
        correlationData.returned?.let { returned ->
          error(
            "RabbitMQ returned outbox event id=$eventId replyCode=${returned.replyCode} replyText=${returned.replyText}"
          )
        }
        outboxStateService.markSent(event.id)
        outboxMetrics.recordPublishSuccess()
      } catch (ex: Exception) {
        logger.warn("Failed to publish outbox event id={}", event.id, ex)
        outboxStateService.markFailed(event.id ?: return@forEach, ex)
        outboxMetrics.recordPublishFailure()
      }
    }
    refreshMetrics()
  }
  fun refreshMetrics() {
    val now = Instant.now()
    val pendingStatuses = listOf(OutboxStatus.PENDING, OutboxStatus.FAILED, OutboxStatus.IN_FLIGHT)
    val oldestReadyCreatedAt = outboxEventRepo.findOldestReadyCreatedAt(pendingStatuses, now)
    val oldestReadyAgeSeconds = oldestReadyCreatedAt
      ?.let { ChronoUnit.SECONDS.between(it, now).coerceAtLeast(0) }
      ?: 0

    outboxMetrics.updateSnapshot(
      pendingCount = outboxEventRepo.countByStatusIn(pendingStatuses),
      failedCount = outboxEventRepo.countByStatus(OutboxStatus.FAILED),
      oldestReadyAgeSeconds = oldestReadyAgeSeconds,
    )
  }

  companion object {
    private val logger = LoggerFactory.getLogger(EnrollmentOutboxPublisher::class.java)
  }
}
