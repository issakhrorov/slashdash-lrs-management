package dev.slashdash.lrs_client.controller.rest.user

import dev.slashdash.lrs_client.dto.common.ResponseDTO
import dev.slashdash.lrs_client.dto.user.UserActivateDTO
import dev.slashdash.lrs_client.dto.user.UserDeactivateDTO
import dev.slashdash.lrs_client.service.user.IUserService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping($$"/${api.path}/user")
class UserController(
  val studentService: IUserService,
) {
  @PostMapping("/deactivate")
  fun deactivateUser(
    @RequestBody dto: UserDeactivateDTO,
  ): ResponseDTO<Unit> {
    studentService.deactivate(dto.user_id)
    return ResponseDTO.ok()
  }

  @PostMapping("/activate")
  fun activateUser(
    @RequestBody dto: UserActivateDTO,
  ): ResponseDTO<Unit> {
    studentService.activate(dto.user_id)
    return ResponseDTO.ok()
  }
}
