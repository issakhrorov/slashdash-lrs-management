package dev.slashdash.lrs_client.repo.courseStructure

import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CourseModuleRepo : JpaRepository<CourseModule, Long> {
  fun findAllByCourseIdOrderByModuleOrderAsc(courseId: Long): List<CourseModule>
  fun deleteAllByCourseId(courseId: Long)
}

