package dev.slashdash.lrs_client.repo.courseStructure

import dev.slashdash.lrs_client.domain.courseStructure.CourseModuleBlock
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CourseModuleBlockRepo : JpaRepository<CourseModuleBlock, Long> {
  fun findAllByCourseIdOrderByModuleModuleOrderAscBlockOrderAsc(courseId: Long): List<CourseModuleBlock>
  fun deleteAllByCourseId(courseId: Long)
}

