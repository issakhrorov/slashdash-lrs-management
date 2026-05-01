package dev.slashdash.lrs_client.model.courseStructure

import dev.slashdash.lrs_client.model.course.Course
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.OffsetDateTime

@Entity
@Table(
  name = "course_module_block",
  uniqueConstraints = [
    UniqueConstraint(
      name = "uq_course_module_block_module_order",
      columnNames = ["course_module_id", "block_order"]
    )
  ],
  indexes = [
    Index(name = "idx_course_module_block_module", columnList = "course_module_id"),
    Index(name = "idx_course_module_block_course", columnList = "course_id")
  ]
)
class CourseModuleBlock {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  var id: Long? = null

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id", nullable = false)
  var course = Course()

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "course_module_id", nullable = false)
  var module = CourseModule()

  @Column(name = "block_order", nullable = false)
  var blockOrder: Int = 0

  @Column(name = "block_external_id")
  var blockId: String? = null

  var family: String? = null
  var variant: String? = null
  var type: String? = null

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  var createdAt: OffsetDateTime = OffsetDateTime.now()

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: OffsetDateTime = OffsetDateTime.now()
}
