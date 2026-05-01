package dev.slashdash.lrs_client.controller.internal

import dev.slashdash.lrs_client.dto.block.ParseResponse
import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.dto.course.CourseInfoDTO
import dev.slashdash.lrs_client.dto.courseStructure.CourseModuleDTO
import dev.slashdash.lrs_client.dto.courseStructure.toDTO
import dev.slashdash.lrs_client.service.course.ICourseService
import dev.slashdash.lrs_client.service.courseStructure.TincanParserService
import dev.slashdash.lrs_client.service.courseStructure.XapiModuleDTO
import dev.slashdash.lrs_client.service.courseStructure.block.ICourseModuleBlockService
import dev.slashdash.lrs_client.service.courseStructure.module.ICourseModuleService
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.io.File
import java.nio.file.Path

@RestController
@RequestMapping($$"/${api.path:project/api/v1}/internal/courses")
class CourseStructureInternalController(
  private val courseService: ICourseService,
  private val courseModuleService: ICourseModuleService,
  private val courseModuleBlockService: ICourseModuleBlockService,
  private val tincanParserService: TincanParserService,
  @Value($$"${slash.articulate.root.folder}")
  private val articulateRootFolder: String,
) {
  @GetMapping("/{id}")
  fun getCourseInfo(
    @PathVariable id: Long,
  ): ResponseDTO<CourseInfoDTO> {
    val course = courseService.getById(id)
    return ResponseDTO.ok(CourseInfoDTO().toDTO(course))
  }

  @GetMapping("/xapi/{xapiId}")
  fun getCoursesByXapiId(
    @PathVariable xapiId: String,
  ): ResponseDTO<CourseInfoDTO> {
    val course = courseService.getByXapiId(xapiId)
    return ResponseDTO.ok(CourseInfoDTO().toDTO(course))
  }

  @GetMapping("/{id}/modules")
  fun getModules(
    @PathVariable id: Long,
  ): ResponseDTO<List<CourseModuleDTO>> {
    val modules = courseModuleService.getAllByCourse(id).map { it.toDTO() }
    return ResponseDTO.ok(modules)
  }

  @GetMapping("/xapi/{xapiId}/modules")
  fun getModules(
    @PathVariable xapiId: String,
  ): ResponseDTO<List<CourseModuleDTO>> {
    val course = courseService.getByXapiId(xapiId)
    val modules = courseModuleService.getAllByCourse(course.id).map { it.toDTO() }
    return ResponseDTO.ok(modules)
  }

  @GetMapping("/{id}/blocks")
  fun getBlocks(
    @PathVariable id: Long,
  ): ResponseDTO<ParseResponse> {
    val parseResponse = courseModuleBlockService.getParseResponseByCourse(id)
    return ResponseDTO.ok(parseResponse)
  }

  @GetMapping("/{id}/structure")
  fun getStructureTree(
    @PathVariable id: Long,
  ): ResponseDTO<List<XapiModuleDTO>> {
    val courseDir: File = Path.of(articulateRootFolder, id.toString()).toFile()
    val tree = tincanParserService.extractCourseStructure(courseDir, id)
    return ResponseDTO.ok(tree)
  }
}
