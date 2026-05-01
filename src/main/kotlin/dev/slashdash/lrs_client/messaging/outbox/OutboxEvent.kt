package dev.slashdash.lrs_client.messaging.outbox

import java.time.Instant
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.UpdateTimestamp

@Entity
@Table(name = "outbox_event")
class OutboxEvent(
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  val id: Long? = null,

  @Column(name = "aggregate_type")
  val aggregateType: String? = null,

  @Column(name = "aggregate_id")
  val aggregateId: String? = null,

  @Column(name = "payload_type", nullable = false)
  val payloadType: String,

  @Column(name = "exchange", nullable = false)
  val exchange: String,

  @Column(name = "routing_key", nullable = false)
  val routingKey: String,

  @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT")
  val payloadJson: String,

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  var status: OutboxStatus = OutboxStatus.PENDING,

  @Column(name = "attempts", nullable = false)
  var attempts: Int = 0,

  @Column(name = "next_attempt_at", nullable = false)
  var nextAttemptAt: Instant = Instant.now(),

  @Column(name = "created_at", nullable = false)
  val createdAt: Instant = Instant.now(),

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: Instant = Instant.now(),

  @Column(name = "sent_at")
  var sentAt: Instant? = null,

  @Column(name = "last_error", columnDefinition = "TEXT")
  var lastError: String? = null,
) {
  constructor() : this(
    aggregateType = null,
    aggregateId = null,
    payloadType = "",
    exchange = "",
    routingKey = "",
    payloadJson = "",
  )
}

enum class OutboxStatus {
  PENDING,
  IN_FLIGHT,
  SENT,
  FAILED,
}
