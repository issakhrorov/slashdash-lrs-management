package dev.slashdash.lrs_client.service.courseStructure.module

import dev.slashdash.lrs_client.domain.course.Course
import dev.slashdash.lrs_client.domain.courseStructure.CourseModule
import dev.slashdash.lrs_client.repo.courseStructure.CourseModuleRepo
import org.springframework.stereotype.Service

@Service
class CourseModuleService(
  private val mainRepo: CourseModuleRepo,
) : ICourseModuleService {
  override fun create(entities: List<CourseModule>, course: Course) {
    mainRepo.deleteAllByCourseId(course.id)

    var count = 1
    entities.forEach {
      it.apply {
        this.course = course
        this.moduleOrder = count++
      }
    }

    mainRepo.saveAll(entities)
  }

  override fun getAllByCourse(courseId: Long): List<CourseModule> {
    return mainRepo.findAllByCourseIdOrderByModuleOrderAsc(courseId)
  }
}

