package dev.slashdash.lrs_client.controller.rest.enrollment

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentActivateDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentBatchCreateDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentBatchResponseDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentCreateDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentDeactivateDTO
import dev.slashdash.lrs_client.dto.enrollment.EnrollmentResultDTO
import dev.slashdash.lrs_client.service.enrollment.IEnrollmentService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping($$"/${api.path:project/api/v1}/enrollments")
class EnrollmentController(
  private val enrollmentService: IEnrollmentService
) {
  @PostMapping("/enroll")
  fun enrollBatch(
    @RequestBody dto: EnrollmentBatchCreateDTO,
  ): ResponseDTO<EnrollmentBatchResponseDTO> {
    val result = enrollmentService.enrollBatch(dto.course_id, dto.user_ids)
    return ResponseDTO.ok(EnrollmentBatchResponseDTO(dto.course_id, result))
  }

  @PostMapping("/enroll/single")
  fun enrollSingle(
    @RequestBody dto: EnrollmentCreateDTO,
  ): ResponseDTO<EnrollmentResultDTO> {
    val result = enrollmentService.enroll(dto.course_id, dto.user_id)
    return ResponseDTO.ok(result)
  }

  @PostMapping("/deactivate")
  fun deactivateEnrollment(
    @RequestBody dto: EnrollmentDeactivateDTO,
  ): ResponseDTO<Unit> {
    enrollmentService.deactivate(dto.course_id, dto.user_id)
    return ResponseDTO.ok()
  }


  @PostMapping("/activate")
  fun activateEnrollment(
    @RequestBody dto: EnrollmentActivateDTO,
  ): ResponseDTO<Unit> {
    enrollmentService.activate(dto.course_id, dto.user_id)
    return ResponseDTO.ok()
  }
}