package dev.slashdash.lrs_client.model.enrollment

import dev.slashdash.lrs_client.model.user.User
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import jakarta.validation.constraints.NotNull
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(
  uniqueConstraints = [UniqueConstraint(
    name = "unique_enrollment_student_course",
    columnNames = ["student_id", "course_id"],
  )]
)
class Enrollment {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  var id: Long = 0

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "users_id")
  @NotNull
  var user: User = User()

  @Column(name = "course_id", nullable = false)
  var courseId: Long = 0

  @Column(nullable = false)
  var active: Boolean = true

  @Column(name = "registration_uuid")
  var registrationUuid: UUID = UUID.randomUUID()

  @Column(name = "jwt", nullable = false)
  var jwt: String = ""

  @Column(name = "active_module_id")
  var activeModuleId: String? = null

  @Column(name = "progress_sent_at")
  var progressSentAt: OffsetDateTime? = null

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  var createdAt: OffsetDateTime = OffsetDateTime.now()

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: OffsetDateTime = OffsetDateTime.now()
}
