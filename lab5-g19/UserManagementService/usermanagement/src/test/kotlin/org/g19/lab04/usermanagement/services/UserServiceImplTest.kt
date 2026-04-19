
package org.g19.lab04.usermanagement.services

import org.g19.lab04.usermanagement.dtos.CreateUserDTO
import org.g19.lab04.usermanagement.entities.Role
import org.g19.lab04.usermanagement.entities.UserEntity
import org.g19.lab04.usermanagement.exceptions.UserNotFoundException
import org.g19.lab04.usermanagement.repositories.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class UserServiceImplTest {

    @Mock
    lateinit var userRepository: UserRepository

    @InjectMocks
    lateinit var userService: UserServiceImpl

    @Test
    fun `getUserById should return user when found`() {
        val id = UUID.randomUUID()
        val user = UserEntity(
            id = id,
            firstName = "Mario",
            lastName = "Rossi",
            email = "mario@example.com",
            phoneNumber = "1234567890",
            eligible = true,
            role = Role.CUSTOMER
        )

        whenever(userRepository.findById(id)).thenReturn(Optional.of(user))

        val result = userService.getUser(id)

        assertEquals("Mario", result.firstName)
        assertEquals("mario@example.com", result.email)
        verify(userRepository).findById(id)
    }

    @Test
    fun `getUserById should throw UserNotFoundException if user not found`() {
        val id = UUID.randomUUID()
        whenever(userRepository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows(UserNotFoundException::class.java) {
            userService.getUser(id)
        }

        assertEquals("User with id $id not found.", exception.message)
        verify(userRepository).findById(id)
    }

    @Test
    fun `deleteUser should remove user if it exists`() {
        val id = UUID.randomUUID()

        whenever(userRepository.existsById(eq(id))).thenReturn(true)
        doNothing().whenever(userRepository).deleteById(eq(id))

        userService.deleteUser(id)

        verify(userRepository).existsById(eq(id))
        verify(userRepository).deleteById(eq(id))
    }

    @Test
    fun `deleteUser should throw if user not found`() {
        val id = UUID.randomUUID()

        whenever(userRepository.existsById(id)).thenReturn(false)

        val exception = assertThrows(UserNotFoundException::class.java) {
            userService.deleteUser(id)
        }

        assertEquals("User with id $id not found.", exception.message)
        verify(userRepository).existsById(id)
        verify(userRepository, never()).deleteById(any())
    }

    @Test
    fun `createUser should save and return new user`() {
        val dto = CreateUserDTO(
            firstName = "Anna",
            lastName = "Bianchi",
            email = "anna@example.com",
            phoneNumber = "123123123",
            eligible = true,
            role = Role.FLEET_MANAGER
        )

        val savedUser = UserEntity(
            id = UUID.randomUUID(),
            firstName = dto.firstName!!,
            lastName = dto.lastName!!,
            email = dto.email!!,
            phoneNumber = dto.phoneNumber!!,
            eligible = dto.eligible!!,
            role = dto.role!!
        )

        whenever(userRepository.save(any<UserEntity>())).thenReturn(savedUser)

        val result = userService.createUser(dto)

        assertEquals("Anna", result.firstName)
        assertEquals(Role.FLEET_MANAGER, result.role)
        verify(userRepository).save(any())
    }

    @Test
    fun `updateUser should modify and return updated user`() {
        val id = UUID.randomUUID()
        val existing = UserEntity(
            id = id,
            firstName = "Old",
            lastName = "Name",
            email = "old@example.com",
            phoneNumber = "0000000000",
            eligible = true,
            role = Role.STAFF
        )

        val updateDto = CreateUserDTO(
            firstName = "Updated",
            lastName = "Name",
            email = "updated@example.com",
            phoneNumber = "0000000000",
            eligible = false,
            role = Role.STAFF
        )

        val updated = existing.copy(
            firstName = updateDto.firstName!!,
            lastName = updateDto.lastName!!,
            email = updateDto.email!!,
            phoneNumber = updateDto.phoneNumber!!,
            eligible = updateDto.eligible!!,
            role = updateDto.role!!
        )

        whenever(userRepository.findById(id)).thenReturn(Optional.of(existing))
        whenever(userRepository.save(any<UserEntity>())).thenReturn(updated)

        val result = userService.updateUser(id, updateDto)

        assertEquals("Updated", result.firstName)
        assertEquals("updated@example.com", result.email)
        assertFalse(result.eligible == true)
        verify(userRepository).findById(id)
        verify(userRepository).save(any())
    }

    @Test
    fun `updateUser should throw if user not found`() {
        val id = UUID.randomUUID()
        val updateDto = CreateUserDTO(
            firstName = "Ghost",
            lastName = "User",
            email = "ghost@example.com",
            phoneNumber = "0000000000",
            eligible = true,
            role = Role.CUSTOMER
        )

        whenever(userRepository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows(UserNotFoundException::class.java) {
            userService.updateUser(id, updateDto)
        }

        assertEquals("User with id $id not found.", exception.message)
        verify(userRepository).findById(id)
        verify(userRepository, never()).save(any())
    }
}
