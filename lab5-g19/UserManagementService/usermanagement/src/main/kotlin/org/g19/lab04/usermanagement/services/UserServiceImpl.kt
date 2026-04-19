package org.g19.lab04.usermanagement.services

import org.g19.lab04.usermanagement.dtos.CreateUserDTO
import org.g19.lab04.usermanagement.dtos.EligibilityResponseDTO
import org.g19.lab04.usermanagement.dtos.UserDTO
import org.g19.lab04.usermanagement.entities.UserEntity
import org.g19.lab04.usermanagement.exceptions.*
import org.g19.lab04.usermanagement.repositories.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.*

import org.g19.lab04.usermanagement.entities.Role.CUSTOMER
import org.springframework.http.ResponseEntity

@Service
class UserServiceImpl(
    private val userRepository: UserRepository
) : UserService {

    private val logger = LoggerFactory.getLogger(UserServiceImpl::class.java)

    override fun createUser(dto: CreateUserDTO): UserDTO {
        logger.info("Creating user: ${dto.email}")

        val email = dto.email ?: throw InvalidUserDataException("Email is required")
        if (!email.matches(Regex("^[\\w-.]+@[\\w-]+\\.[a-zA-Z]{2,}\$"))) {
            throw InvalidUserDataException("Invalid email format")
        }

        if (userRepository.existsByEmail(email))
            throw DuplicateUserException(email)

        val firstName = dto.firstName ?: throw InvalidUserDataException("First name is required")
        val lastName = dto.lastName ?: throw InvalidUserDataException("Last name is required")
        val phoneNumber = dto.phoneNumber ?: throw InvalidUserDataException("Phone number is required")
        val role = dto.role ?: throw InvalidUserDataException("Role is required")
        val eligible = dto.eligible ?: throw InvalidUserDataException("Eligibility is required")

        if (!phoneNumber.matches(Regex("^\\+?\\d{8,15}$"))) {
            throw InvalidUserDataException("Invalid phone number format")
        }

        val entity = UserEntity(
            id = dto.id,
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = phoneNumber,
            eligible = eligible,
            role = role
        )

        return userRepository.save(entity).toDTO()
    }



    override fun getUser(id: UUID): UserDTO {
        logger.info("Fetching user with ID: $id")
        return userRepository.findById(id)
            .orElseThrow { UserNotFoundException("$id") }
            .toDTO()
    }

    override fun updateUser(id: UUID, dto: CreateUserDTO): UserDTO {
        logger.info("Updating user with ID: $id")
        val existing = userRepository.findById(id)
            .orElseThrow { UserNotFoundException("$id") }

        val updated = existing.copy(
            firstName = dto.firstName ?: existing.firstName,
            lastName = dto.lastName ?: existing.lastName,
            email = dto.email ?: existing.email,
            phoneNumber = dto.phoneNumber ?: existing.phoneNumber,
            eligible = dto.eligible ?: existing.eligible,
            role = dto.role ?: existing.role
        )

        return userRepository.save(updated).toDTO()
    }

    override fun deleteUser(id: UUID) {
        logger.info("Deleting user with ID: $id")
        if (!userRepository.existsById(id)) {
            throw UserNotFoundException("$id")
        }
        userRepository.deleteById(id)
        logger.info("User with ID: $id deleted successfully.")
    }

    override fun checkEligibility(id: UUID): EligibilityResponseDTO {
        logger.info("Checking eligibility for user ID: $id")
        val user = userRepository.findById(id)
            .orElseThrow { UserNotFoundException("$id") }

        if (user.role != CUSTOMER) {
            logger.warn("Eligibility requested for non-customer user ID: $id")
            throw EligibilityNotAvailableException("$id")
        }

        return EligibilityResponseDTO(
            isEligible = user.eligible,
            customerId = user.id ?: throw IllegalStateException("User ID is null")
        )
    }


    private fun CreateUserDTO.toEntity() = UserEntity(
        firstName = this.firstName ?: "Unknown",
        lastName = this.lastName ?: "Unknown",
        email = this.email ?: throw IllegalArgumentException("Email is required"),
        phoneNumber = this.phoneNumber ?: "",
        eligible = this.eligible ?: true,
        role = this.role ?: throw IllegalArgumentException("Role is required")
    )

    private fun UserEntity.toDTO() = UserDTO(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        phoneNumber = this.phoneNumber,
        eligible = this.eligible,
        role = this.role
    )

    override fun getUsers(): List<UserDTO> {
        return userRepository.findAll().map { it.toDTO() }
    }

}
