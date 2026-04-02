package dev.slashdash.lrs_client.model.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Size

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
}

