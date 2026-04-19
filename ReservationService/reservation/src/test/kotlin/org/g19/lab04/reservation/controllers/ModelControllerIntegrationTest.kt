package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.repositories.ModelRepository
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Assertions.assertFalse
import org.springframework.test.annotation.Rollback
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional
import java.util.*


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class ModelControllerIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var modelRepository: ModelRepository

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `should return 200 and empty list when no models exist`() {
        mockMvc.get("/api/v1/models") {
            param("page", "0")
            param("size", "10")
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.content").isArray()
            jsonPath("$.content").isEmpty()
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_single_model.sql")
    fun `getModel should return DTO when model exists`() {
        val existingId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000") // must match ID from SQL

        mockMvc.get("/api/v1/models/$existingId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.manufacturer") { value("Honda") }
            jsonPath("$.model") { value("Civic") }
            jsonPath("$.modelYear") { value(2022) }
            jsonPath("$.category") { value("BASIC") }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `createModel should return 201 Created and persist model`() {
        val request = """
        {
          "model": "Corolla",
          "manufacturer": "Toyota",
          "modelYear": 2023,
          "segment": "COMPACT",
          "numberOfDoors": 4,
          "seatingCapacity": 5,
          "luggageCapacity": 320,
          "category": "BASIC",
          "pricing": {
            "costPerDay": 45.0,
            "modelId": null
          },
          "vehicle": []
        }
    """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = request
        }.andExpect {
            status { isCreated() }
            header { string("Location", startsWith("/api/v1/models/")) }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.manufacturer") { value("Toyota") }
            jsonPath("$.model") { value("Corolla") }
            jsonPath("$.pricing.costPerDay") { value(45.0) }
        }
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_single_model.sql")
    fun `updateModel should return 200 OK and update model fields`() {
        val existingId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000") // same as SQL

        val request = """
        {
          "model": "Civic",
          "manufacturer": "Honda",
          "modelYear": 2025,
          "segment": "SUV",
          "numberOfDoors": 5,
          "seatingCapacity": 7,
          "luggageCapacity": 400,
          "category": "LUXURY",
          "pricing": {
            "costPerDay": 85.0,
            "modelId": null
          },
          "vehicle": []
        }
    """.trimIndent()
        // if pricing has an id  the test fails(infinite recursion problem);
        // this is just a workaround, creating a new pricing for every update
        mockMvc.put("/api/v1/models/$existingId") {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = request
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.modelYear") { value(2025) }
            jsonPath("$.segment") { value("SUV") }
            jsonPath("$.category") { value("LUXURY") }
            jsonPath("$.pricing.costPerDay") { value(85.0) }
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `should delete model and return 204`() {

        val model = ModelEntity(
            model = "Civic",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC
        )
        modelRepository.save(model)

        mockMvc.delete("/api/v1/models/${model.id}")
            .andExpect {
                status { isNoContent() } // 204
            }

        assertFalse(modelRepository.findById(model.id!!).isPresent)
    }

    @Test
    fun `should return 404 when deleting non-existing model`() {
        val nonExistentId = UUID.fromString("123e4567-e89b-12d3-a456-426614174999")

        mockMvc.delete("/api/v1/models/$nonExistentId")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    fun `should return 404 when getting non-existing model`() {
        val nonExistentId = UUID.fromString("111e4567-e89b-12d3-a456-426614174000")

        mockMvc.get("/api/v1/models/$nonExistentId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }
    @Test
    fun `should return 400 when creating model with missing required fields`() {
        val invalidJson = """
        {
            "model": null,
            "manufacturer": null,
            "modelYear": 2022,
            "segment": "COMPACT",
            "numberOfDoors": 4,
            "seatingCapacity": 5,
            "luggageCapacity": 300,
            "category": "BASIC",
            "pricing": {
                "costPerDay": 60.0,
                "modelId": null
            },
            "vehicle": []
        }
    """.trimIndent()

        mockMvc.post("/api/v1/models") {
            contentType = MediaType.APPLICATION_JSON
            content = invalidJson
        }.andExpect {
            status { isBadRequest() } // or 500 if backend doesn’t validate inputs properly
        }
    }
    @Test
    fun `should return 404 when updating non-existing model`() {
        val id = UUID.fromString("000e4567-e89b-12d3-a456-426614174000")

        val updateJson = """
        {
            "model": "Civic",
            "manufacturer": "Honda",
            "modelYear": 2022,
            "segment": "COMPACT",
            "numberOfDoors": 4,
            "seatingCapacity": 5,
            "luggageCapacity": 300,
            "category": "BASIC",
            "pricing": {
                "costPerDay": 70.0,
                "modelId": null
            },
            "vehicle": []
        }
    """.trimIndent()

        mockMvc.put("/api/v1/models/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = updateJson
        }.andExpect {
            status { isNotFound() }
        }
    }




}

