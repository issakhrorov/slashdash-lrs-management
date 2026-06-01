package dev.slashdash.lrs_client.dto.course

import dev.slashdash.lrs_client.domain.course.Course
import org.springframework.web.multipart.MultipartFile
import java.math.BigDecimal

data class CourseCreateDTO(
  val id: Long,
  val file: MultipartFile,
  val index_file: MultipartFile? = null,
  val data_js_file: MultipartFile? = null,
)

data class CourseInfoDTO(
  var id: Long? = null,
  var file: String? = null,
  var indexFile: String? = null,
  var modulesCount: Int? = null,
  var xapiId: String? = null,
  var progressPerModuleInPercent: BigDecimal? = null,
) {
  fun toDTO(entity: Course): CourseInfoDTO {
    this.id = entity.id
    this.file = entity.file
    this.indexFile = entity.indexFile
    this.modulesCount = entity.modulesCount
    this.xapiId = entity.xapiId
    this.progressPerModuleInPercent = entity.progressPerModuleInPercent
    return this
  }
}
