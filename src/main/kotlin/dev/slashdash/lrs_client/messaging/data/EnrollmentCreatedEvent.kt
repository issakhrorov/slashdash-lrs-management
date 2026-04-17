package dev.slashdash.lrs_client.messaging.data

import dev.slashdash.lrs_client.external.dto.request.CourseModuleDTO
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.util.UUID

data class EnrollmentCreatedEvent(
  val eventId: UUID,
  val occurredAt: Long,
  val enrollmentId: Long,
  val registrationUuid: UUID,
  val courseId: Long,
  val courseModules: List<CourseModuleDTO>,
)

object EnrollmentCreatedMessaging {
  const val EXCHANGE = "lrs.domain.events"
  const val ROUTING_KEY = "enrollment.created.v1"
  const val QUEUE = "progress.enrollment-created.v1"
  const val DEAD_LETTER_EXCHANGE = "lrs.domain.events.dlx"
  const val DEAD_LETTER_ROUTING_KEY = "enrollment.created.v1.dead"
  const val DEAD_LETTER_QUEUE = "progress.enrollment-created.v1.dlq"
  const val PAYLOAD_TYPE = "EnrollmentCreatedEvent"
}
