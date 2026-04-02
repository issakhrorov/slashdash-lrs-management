package dev.slashdash.lrs_client.external.service

import dev.slashdash.lrs_client.external.client.ProgressServiceClient
import dev.slashdash.lrs_client.external.dto.request.EnrollmentDTO
import dev.slashdash.lrs_client.external.dto.request.EnrollmentWithStructureDTO
import org.springframework.stereotype.Service

@Service
class ProgressService(
  val client: ProgressServiceClient
) {
  fun newEnrollment(dto: EnrollmentWithStructureDTO) {
    client.newEnrollment(dto)
  }
}