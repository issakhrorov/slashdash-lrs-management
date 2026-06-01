package dev.slashdash.lrs_client.messaging.outbox

import com.fasterxml.jackson.databind.ObjectMapper
import dev.slashdash.lrs_client.integration.dto.request.CourseModuleDTO
import dev.slashdash.lrs_client.messaging.data.EnrollmentCreatedEvent
import dev.slashdash.lrs_client.messaging.data.EnrollmentCreatedMessaging
import java.util.UUID
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class EnrollmentOutboxService(
  private val outboxEventRepo: OutboxEventRepo,
  private val objectMapper: ObjectMapper,
) {
  @Transactional
  fun enqueueEnrollmentCreated(
    enrollmentId: Long,
    registrationUuid: UUID,
    courseId: Long,
    courseModules: List<CourseModuleDTO>,
  ) {
    val event = EnrollmentCreatedEvent(
      eventId = UUID.randomUUID(),
      occurredAt = System.currentTimeMillis(),
      enrollmentId = enrollmentId,
      registrationUuid = registrationUuid,
      courseId = courseId,
      courseModules = courseModules,
    )

    outboxEventRepo.save(
      OutboxEvent(
        aggregateType = "Enrollment",
        aggregateId = enrollmentId.toString(),
        payloadType = EnrollmentCreatedMessaging.PAYLOAD_TYPE,
        exchange = EnrollmentCreatedMessaging.EXCHANGE,
        routingKey = EnrollmentCreatedMessaging.ROUTING_KEY,
        payloadJson = objectMapper.writeValueAsString(event),
      )
    )
  }
}
