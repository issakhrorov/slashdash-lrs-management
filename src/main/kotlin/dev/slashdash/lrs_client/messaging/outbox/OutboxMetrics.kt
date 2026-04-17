package dev.slashdash.lrs_client.messaging.outbox

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.Gauge
import io.micrometer.core.instrument.MeterRegistry
import java.util.concurrent.atomic.AtomicLong
import org.springframework.stereotype.Component

@Component
class OutboxMetrics(
  meterRegistry: MeterRegistry,
) {
  private val pendingCount = AtomicLong(0)
  private val failedCount = AtomicLong(0)
  private val oldestReadyAgeSeconds = AtomicLong(0)

  private val publishSuccessCounter: Counter =
    meterRegistry.counter("messaging.outbox.publish.success", "payload_type", "EnrollmentCreatedEvent")
  private val publishFailureCounter: Counter =
    meterRegistry.counter("messaging.outbox.publish.failure", "payload_type", "EnrollmentCreatedEvent")

  init {
    Gauge.builder("messaging.outbox.pending.count", pendingCount) { it.get().toDouble() }
      .description("Number of outbox events still waiting to be published")
      .register(meterRegistry)
    Gauge.builder("messaging.outbox.failed.count", failedCount) { it.get().toDouble() }
      .description("Number of outbox events currently in failed state")
      .register(meterRegistry)
    Gauge.builder("messaging.outbox.oldest_ready.age.seconds", oldestReadyAgeSeconds) { it.get().toDouble() }
      .description("Age in seconds of the oldest ready-to-publish outbox event")
      .register(meterRegistry)
  }

  fun recordPublishSuccess() {
    publishSuccessCounter.increment()
  }

  fun recordPublishFailure() {
    publishFailureCounter.increment()
  }

  fun updateSnapshot(
    pendingCount: Long,
    failedCount: Long,
    oldestReadyAgeSeconds: Long,
  ) {
    this.pendingCount.set(pendingCount)
    this.failedCount.set(failedCount)
    this.oldestReadyAgeSeconds.set(oldestReadyAgeSeconds)
  }
}
