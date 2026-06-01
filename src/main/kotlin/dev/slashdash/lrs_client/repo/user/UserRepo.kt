package dev.slashdash.lrs_client.repo.user

import dev.slashdash.lrs_client.domain.user.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepo : JpaRepository<User, Long> {
  fun findFirstByEmailAndActiveTrue(email: String): User?
  fun findByIdAndActiveTrue(id: Long): User?
  fun findFirstByFirstnameAndLastnameAndActiveTrue(firstname: String, lastname: String): User?
}