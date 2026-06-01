package dev.slashdash.lrs_client.service.user

import dev.slashdash.lrs_client.infrastructure.exception.CustomConflictException
import dev.slashdash.lrs_client.infrastructure.exception.CustomEntryNotFoundException
import dev.slashdash.lrs_client.domain.user.User
import dev.slashdash.lrs_client.repo.user.UserRepo
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import java.util.Optional

class UserServiceTest {
  private val repo = Mockito.mock(UserRepo::class.java)
  private val service = UserService(repo)

  @Test
  fun `lookup methods delegate to active user queries`() {
    val user = User().apply {
      id = 1L
      email = "user@example.com"
      firstname = "First"
      lastname = "Last"
      active = true
    }
    `when`(repo.findByIdAndActiveTrue(1L)).thenReturn(user)
    `when`(repo.findFirstByEmailAndActiveTrue("user@example.com")).thenReturn(user)
    `when`(repo.findFirstByFirstnameAndLastnameAndActiveTrue("First", "Last")).thenReturn(user)

    assertThat(service.getById(1L)).isSameAs(user)
    assertThat(service.getByEmail("user@example.com")).isSameAs(user)
    assertThat(service.getByName("First", "Last")).isSameAs(user)
  }

  @Test
  fun `getOrCreateById returns active existing user without saving`() {
    val user = User().apply {
      id = 7L
      active = true
    }
    `when`(repo.findById(7L)).thenReturn(Optional.of(user))

    assertThat(service.getOrCreateById(7L)).isSameAs(user)

    verify(repo, Mockito.never()).save(Mockito.any(User::class.java))
  }

  @Test
  fun `getOrCreateById reactivates inactive existing user`() {
    val user = User().apply {
      id = 7L
      active = false
    }
    `when`(repo.findById(7L)).thenReturn(Optional.of(user))
    `when`(repo.save(user)).thenReturn(user)

    val result = service.getOrCreateById(7L)

    assertThat(result.active).isTrue()
    verify(repo).save(user)
  }

  @Test
  fun `getOrCreateById creates placeholder user when missing`() {
    `when`(repo.findById(9L)).thenReturn(Optional.empty())
    `when`(repo.save(Mockito.any(User::class.java))).thenAnswer { it.arguments[0] }

    val result = service.getOrCreateById(9L)

    assertThat(result.id).isEqualTo(9L)
    assertThat(result.email).isEqualTo("user_9@placeholder.local")
    assertThat(result.active).isTrue()
  }

  @Test
  fun `deactivate marks active user inactive`() {
    val user = User().apply {
      id = 3L
      active = true
    }
    `when`(repo.findById(3L)).thenReturn(Optional.of(user))

    service.deactivate(3L)

    assertThat(user.active).isFalse()
    verify(repo).save(user)
  }

  @Test
  fun `activate rejects already active user`() {
    val user = User().apply {
      id = 3L
      active = true
    }
    `when`(repo.findById(3L)).thenReturn(Optional.of(user))

    assertThatThrownBy { service.activate(3L) }
      .isInstanceOf(CustomConflictException::class.java)
  }

  @Test
  fun `activate marks inactive user active`() {
    val user = User().apply {
      id = 4L
      active = false
    }
    `when`(repo.findById(4L)).thenReturn(Optional.of(user))

    service.activate(4L)

    assertThat(user.active).isTrue()
    verify(repo).save(user)
  }

  @Test
  fun `activate and deactivate reject missing or invalid state`() {
    `when`(repo.findById(99L)).thenReturn(Optional.empty())
    `when`(repo.findById(5L)).thenReturn(Optional.of(User().apply {
      id = 5L
      active = false
    }))

    assertThatThrownBy { service.activate(99L) }
      .isInstanceOf(CustomEntryNotFoundException::class.java)
    assertThatThrownBy { service.deactivate(99L) }
      .isInstanceOf(CustomEntryNotFoundException::class.java)
    assertThatThrownBy { service.deactivate(5L) }
      .isInstanceOf(CustomConflictException::class.java)
  }
}
