package org.g19.lab04.usermanagement.controllers

import org.g19.lab04.usermanagement.dtos.CreateUserDTO
import org.g19.lab04.usermanagement.dtos.EligibilityResponseDTO
import org.g19.lab04.usermanagement.dtos.UserDTO
import org.g19.lab04.usermanagement.services.UserService
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.*
import org.springframework.web.bind.annotation.*
import java.net.HttpURLConnection.HTTP_CREATED
import java.util.*

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService
) {

    @PostMapping
    fun createUser(@RequestBody dto: CreateUserDTO): ResponseEntity<UserDTO> {
        val created = userService.createUser(dto)
        return status(HTTP_CREATED)
            .header("Location", "/api/v1/users/${created.id}")
            .body(created)
    }

    @GetMapping("/{id}")
    fun getUser(@PathVariable id: UUID): ResponseEntity<UserDTO> {
        return ok(userService.getUser(id))
    }

    @PutMapping("/{id}")
    fun updateUser(
        @PathVariable id: UUID,
        @RequestBody dto: CreateUserDTO
    ): ResponseEntity<UserDTO> {
        return ok(userService.updateUser(id, dto))
    }

    @DeleteMapping("/{id}")
    fun deleteUser(@PathVariable id: UUID): ResponseEntity<Void> {
        userService.deleteUser(id)
        return noContent().build()
    }

    @GetMapping("/{id}/eligibility")
    fun checkEligibility(@PathVariable id: UUID): ResponseEntity<EligibilityResponseDTO> {
        return ok(userService.checkEligibility(id))
    }

    @GetMapping
    fun getUsers(): ResponseEntity<List<UserDTO>> {
        return ok(userService.getUsers())
    }


}
