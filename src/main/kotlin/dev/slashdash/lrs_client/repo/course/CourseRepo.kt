package dev.slashdash.lrs_client.repo.course

import dev.slashdash.lrs_client.domain.course.Course
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CourseRepo : JpaRepository<Course, Long> {
  fun findFirstByXapiId(xapiId: String): Course?
}

