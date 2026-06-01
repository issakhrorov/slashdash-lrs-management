package dev.slashdash.lrs_client.domain.courseStructure

import dev.slashdash.lrs_client.domain.course.Course
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(name = "xapi_course_module")
class CourseModule {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  var id: Long? = null

  var xapiId: String = ""
  var title: String = ""

  @Column(length = 3000)
  var description: String? = null

  var moduleOrder: Int = 0

  @Column(name = "block_count", nullable = false)
  var blockCount: Int = 0

  @Column(name = "lesson_parts_count", nullable = false)
  var lessonPartsCount: Int = 0

  @Column(name = "progress_per_block", nullable = false, precision = 5, scale = 2)
  var progressPerBlock: BigDecimal = BigDecimal.ZERO

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "course_id", nullable = false)
  var course: Course? = null

  @CreationTimestamp
  @Column(name = "created_at", nullable = false)
  var createdAt: OffsetDateTime = OffsetDateTime.now()

  @UpdateTimestamp
  @Column(name = "modified_at", nullable = false)
  var modifiedAt: OffsetDateTime = OffsetDateTime.now()
}
