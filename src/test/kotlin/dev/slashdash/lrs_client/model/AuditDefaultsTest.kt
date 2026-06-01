package dev.slashdash.lrs_client.model

import dev.slashdash.lrs_client.messaging.outbox.OutboxEvent
import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import dev.slashdash.lrs_client.domain.courseStructure.CourseModuleBlock
import dev.slashdash.lrs_client.domain.enrollment.Enrollment
import dev.slashdash.lrs_client.domain.user.User
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class AuditDefaultsTest {
  @Test
  fun `entities initialize audit timestamps`() {
    assertThat(User().createdAt).isNotNull
    assertThat(Enrollment().modifiedAt).isNotNull
    assertThat(Course().createdAt).isNotNull
    assertThat(CourseModule().modifiedAt).isNotNull
    assertThat(CourseModuleBlock().createdAt).isNotNull
    assertThat(OutboxEvent().modifiedAt).isNotNull
  }
}
