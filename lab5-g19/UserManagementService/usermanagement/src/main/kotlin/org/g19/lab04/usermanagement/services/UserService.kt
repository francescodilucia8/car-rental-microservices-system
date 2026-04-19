package org.g19.lab04.usermanagement.services

import org.g19.lab04.usermanagement.dtos.CreateUserDTO
import org.g19.lab04.usermanagement.dtos.EligibilityResponseDTO
import org.g19.lab04.usermanagement.dtos.UserDTO
import org.springframework.http.ResponseEntity
import java.util.*

interface UserService {
    fun createUser(dto: CreateUserDTO): UserDTO
    fun getUser(id: UUID): UserDTO
    fun updateUser(id: UUID, dto: CreateUserDTO): UserDTO
    fun deleteUser(id: UUID)
    fun checkEligibility(id: UUID): EligibilityResponseDTO
    fun getUsers(): List<UserDTO>
}
