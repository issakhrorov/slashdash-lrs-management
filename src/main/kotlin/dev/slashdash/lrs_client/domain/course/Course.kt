package dev.slashdash.lrs_client.domain.course

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table
open class Course {
  @Id
  open var id: Long = 0

  @Column(length = 3000)
  var file: String = ""

  @Column(length = 3000)
  var indexFile: String = ""

  @Column(length = 3000)
  var dataJsFile: String = ""

  var progressPerModuleInPercent: BigDecimal? = null
  var modulesCount: Int? = null
  var xapiId: String = ""

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  var createdAt: OffsetDateTime = OffsetDateTime.now()

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: OffsetDateTime = OffsetDateTime.now()
}
