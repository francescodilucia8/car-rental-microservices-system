
package org.g19.lab04.usermanagement.controllers

import org.g19.lab04.usermanagement.IntegrationTest
import org.g19.lab04.usermanagement.entities.Role
import org.g19.lab04.usermanagement.entities.UserEntity
import org.g19.lab04.usermanagement.repositories.UserRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional
import java.util.*
import org.junit.jupiter.api.Assertions.assertFalse
import com.fasterxml.jackson.databind.ObjectMapper

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UserControllerIntegrationTest : IntegrationTest() {

    @Autowired
    lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    fun `should return 404 when getting non-existing user`() {
        val nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000999")
        mockMvc.get("/api/v1/users/$nonExistentId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `should return 404 when deleting non-existing user`() {
        val nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000888")
        mockMvc.delete("/api/v1/users/$nonExistentId")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_single_user.sql")
    fun `getUser should return DTO when user exists`() {
        val knownId = UUID.fromString("00000000-0000-0000-0000-000000000001")
        mockMvc.get("/api/v1/users/$knownId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.firstName") { value("Alice") }
            jsonPath("$.email") { value("alice@example.com") }
            jsonPath("$.role") { value("CUSTOMER") }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `createUser should return 201 Created and persist user`() {
        val request = """
            {
                "firstName": "Luca",
                "lastName": "Verdi",
                "email": "luca.verdi@example.com",
                "phoneNumber": "1112223333",
                "eligible": true,
                "role": "STAFF"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = request
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.firstName") { value("Luca") }
            jsonPath("$.email") { value("luca.verdi@example.com") }
            jsonPath("$.role") { value("STAFF") }
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_single_user.sql")
    fun `updateUser should return 200 OK and update user fields`() {
        val existingId = UUID.fromString("00000000-0000-0000-0000-000000000001")

        val update = """
            {
                "id": "$existingId",
                "firstName": "AliceUpdated",
                "lastName": "White",
                "email": "alice.updated@example.com",
                "phoneNumber": "0001112222",
                "eligible": false,
                "role": "CUSTOMER"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/$existingId") {
            contentType = MediaType.APPLICATION_JSON
            content = update
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.firstName") { value("AliceUpdated") }
            jsonPath("$.email") { value("alice.updated@example.com") }
            jsonPath("$.eligible") { value(false) }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `should delete user and return 204`() {

        val entity = userRepository.save(
            UserEntity(
                firstName = "Temp",
                lastName = "User",
                email = "temp@user.com",
                phoneNumber = "0000000000",
                eligible = true,
                role = Role.STAFF
            )
        )
        val userId = entity.id!!

        mockMvc.delete("/api/v1/users/$userId")
            .andExpect {
                status { isNoContent() }
            }

        assertFalse(userRepository.findById(userId).isPresent)
    }


    @Test
    fun `should return 400 when creating user with missing fields`() {
        val invalidJson = """
            {
                "firstName": null,
                "lastName": null,
                "email": "invalid@example.com",
                "phoneNumber": "0000000000",
                "eligible": true,
                "role": "CUSTOMER"
            }
        """.trimIndent()

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = invalidJson
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun `should return 404 when updating non-existing user`() {
        val id = UUID.fromString("00000000-0000-0000-0000-00000000DEAD")
        val json = """
            {
                "id": "$id",
                "firstName": "Ghost",
                "lastName": "User",
                "email": "ghost@example.com",
                "phoneNumber": "0000000000",
                "eligible": true,
                "role": "CUSTOMER"
            }
        """.trimIndent()

        mockMvc.put("/api/v1/users/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_users.sql")
    fun `should return list of users`() {
        mockMvc.get("/api/v1/users") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.length()") { value(3) }
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql(scripts = ["/sql/clear_users.sql"], executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    fun `should return empty list when no users exist`() {
        mockMvc.get("/api/v1/users")
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.length()") { value(0) }
            }
    }

    @Test
    @Transactional
    @Rollback
    fun `should return 400 when creating user with invalid email`() {
        val invalidUser = mapOf(
            "firstName" to "Gigi",
            "lastName" to "Proietti",
            "email" to "not-an-email",
            "phoneNumber" to "1234567890",
            "eligible" to true,
            "role" to "CUSTOMER"
        )

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(invalidUser)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `should not create user if role is missing`() {
        val userWithoutRole = mapOf(
            "firstName" to "Luca",
            "lastName" to "Neri",
            "email" to "luca@example.com",
            "phoneNumber" to "3333333333",
            "eligible" to true
        )

        mockMvc.post("/api/v1/users") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(userWithoutRole)
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_single_user.sql")
    fun `should return 400 if trying to update user with invalid role`() {
        val id = "10000000-0000-0000-0000-000000000000"

        val update = mapOf(
            "firstName" to "Paolo",
            "lastName" to "Viola",
            "email" to "paolo@example.com",
            "phoneNumber" to "7777777777",
            "eligible" to true,
            "role" to "NON_EXISTENT_ROLE"
        )

        mockMvc.put("/api/v1/users/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(update)
        }.andExpect {
            status { isBadRequest() }
        }
    }

}
