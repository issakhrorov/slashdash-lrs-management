package dev.slashdash.lrs_client.repo.enrollment

import dev.slashdash.lrs_client.domain.enrollment.Enrollment
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EnrollmentRepo : JpaRepository<Enrollment, Long> {
  fun findFirstByUserIdAndCourseId(userId: Long, courseId: Long): Enrollment?
  fun findFirstByUserIdAndCourseIdAndActiveTrue(userId: Long, courseId: Long): Enrollment?
  fun existsByUserIdAndCourseIdAndActiveTrue(userId: Long, courseId: Long): Boolean
  fun findAllByUserIdAndActiveTrue(userId: Long): List<Enrollment>
  fun findAllByCourseIdAndActiveTrue(courseId: Long): List<Enrollment>
  fun countAllByCourseIdAndActiveTrue(courseId: Long): Int
  fun countAllByUserIdAndActiveTrue(userId: Long): Int
  fun findFirstByRegistrationUuidAndActiveTrue(registrationUuid: UUID): Enrollment?
  fun findAllByActiveTrue(): List<Enrollment>

  // Used by nightly republish; requires a shared DB with `documents` table.
  @Query(
    value = """
      SELECT DISTINCT e.id
      FROM enrollment e
      JOIN documents d ON d.registration = e.registration_uuid
      WHERE e.active = TRUE
        AND e.registration_uuid IS NOT NULL
        AND (e.progress_sent_at IS NULL OR e.progress_sent_at < d.updated_at)
    """,
    nativeQuery = true
  )
  fun findEnrollmentIdsWithDocumentUpdatesAfterProgressSentAt(): List<Long>

  @Query("SELECT e FROM Enrollment e WHERE e.jwt = ''")
  fun findAllWithoutJwt(): List<Enrollment>
}

