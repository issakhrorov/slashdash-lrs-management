package dev.slashdash.lrs_client.repo.courseStructure

import dev.slashdash.lrs_client.model.courseStructure.CourseModule
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CourseModuleRepo : JpaRepository<CourseModule, Long> {
  fun findAllByCourseIdOrderByModuleOrderAsc(courseId: Long): List<CourseModule>
  fun findAllByCourseId(courseId: Long): List<CourseModule>
  fun findFirstByXapiId(xapiId: String): CourseModule?
  fun findAllByXapiId(xapiId: String): List<CourseModule>
  fun deleteAllByCourseId(courseId: Long)
}

