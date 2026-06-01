package dev.slashdash.lrs_client.domain.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime

@Entity
@Table(name = "users")
class User {
  @Id
  var id: Long = 0

  @Size(max = 100)
  var firstname: String? = null

  @Size(max = 100)
  var lastname: String? = null

  @Column(name = "email")
  @Email
  var email: String? = null

  @Column(nullable = false)
  var active: Boolean = true

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  var createdAt: OffsetDateTime = OffsetDateTime.now()

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: OffsetDateTime = OffsetDateTime.now()
}
