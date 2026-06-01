package dev.slashdash.lrs_client.service.user

import dev.slashdash.lrs_client.domain.user.User

interface IUserService {
  fun getById(id: Long): User?
  fun getByEmail(email: String): User?
  fun getByName(firstname: String, lastname: String): User?
  fun getOrCreateById(id: Long): User
  fun deactivate(id: Long)
  fun activate(id: Long)
}

