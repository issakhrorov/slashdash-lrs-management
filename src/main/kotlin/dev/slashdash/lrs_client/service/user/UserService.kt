package dev.slashdash.lrs_client.service.user

import dev.slashdash.lrs_client.infrastructure.exception.CustomConflictException
import dev.slashdash.lrs_client.infrastructure.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.infrastructure.exception.LoggedError
import dev.slashdash.lrs_client.domain.user.User
import dev.slashdash.lrs_client.repo.user.UserRepo
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class UserService(
  private val mainRepo: UserRepo,
) : IUserService {

  override fun getById(id: Long): User? =
    mainRepo.findByIdAndActiveTrue(id)

  override fun getByEmail(email: String): User? =
    mainRepo.findFirstByEmailAndActiveTrue(email)

  override fun getByName(firstname: String, lastname: String): User? =
    mainRepo.findFirstByFirstnameAndLastnameAndActiveTrue(firstname, lastname)

  override fun getOrCreateById(id: Long): User {
    val existing = mainRepo.findByIdOrNull(id)
    if (existing != null) {
      if (!existing.active) {
        existing.active = true
        return mainRepo.save(existing)
      }
      return existing
    }
    return mainRepo.save(
      User().apply {
        this.id = id
        this.email = "user_$id@placeholder.local"
        this.active = true
      }
    )
  }

  override fun deactivate(id: Long) {
    val student = mainRepo.findByIdOrNull(id) ?: throw LoggedError(
      CustomEntryNotFoundException("User not found for id=$id")
    )

    if (!student.active) {
      throw LoggedError(CustomConflictException("User with id=$id is already deactivated"))
    }

    student.active = false
    mainRepo.save(student)
  }

  override fun activate(id: Long) {
    val student = mainRepo.findByIdOrNull(id) ?: throw LoggedError(
      CustomEntryNotFoundException("User not found for id=$id")
    )

    if (student.active) {
      throw LoggedError(CustomConflictException("User with id=$id is already active"))
    }

    student.active = true
    mainRepo.save(student)
  }
}

