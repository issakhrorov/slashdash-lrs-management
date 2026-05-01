package dev.slashdash.lrs_client.repo.course

import dev.slashdash.lrs_client.model.course.Course
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CourseRepo : JpaRepository<Course, Long> {
  fun findFirstByXapiId(xapiId: String): Course?
  fun findAllByXapiId(xapiId: String): List<Course>
}

