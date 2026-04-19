package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import org.springframework.test.web.servlet.delete
import org.springframework.transaction.annotation.Transactional
import java.util.*

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional   // roll back after each test method
class VehicleControllerIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    private val baseUrl = "/api/v1/vehicles"

    private val sampleRequest = """
{
  "licencePlate": "AAA-111",
  "vehicleIdentificationNumber": "VIN-AAA",
  "model": {
    "model": "Civic",
    "manufacturer": "Honda",
    "modelYear": 2022,
    "segment": null,
    "numberOfDoors": 4,
    "seatingCapacity": 5,
    "luggageCapacity": 300,
    "category": "BASIC",
    "pricing": {
      "costPerDay": 50.0,
      "model": null
    },
    "vehicle": []
  },
  "technicalSpec": {
    "engineType": "DIESEL",
    "transmission": "AUTOMATIC",
    "driveTrain": "FWD",
    "motorDisplacement": 1600
  }
}
""".trimIndent()



    /* @Test
     fun `should return 200 and empty list when no vehicles exist`() {
         mockMvc.get("$baseUrl") {
             param("page", "0")
             param("size", "10")
             accept = MediaType.APPLICATION_JSON
         }.andExpect {
             status { isOk() }
             content { contentType(MediaType.APPLICATION_JSON) }
             jsonPath(
                 "$.content",
                 matcher = TODO()
             ).isArray()
             jsonPath(
                 "$.content",
                 matcher = TODO()
             ).isEmpty()
         }
     }*/

    @Test
    fun `createVehicle should return 201 and actually persist a Vehicle`() {
        // 1) POST the JSON
        mockMvc.post(baseUrl) {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = sampleRequest
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.licencePlate") { value("AAA-111") }
            jsonPath("$.vehicleIdentificationNumber") { value("VIN-AAA") }
        }

        // 2) Now fetch it back from the repo
        val all = vehicleRepository.findAll()
        assertEquals(1, all.size, "Exactly one Vehicle should have been saved")
        val saved = all[0]

        // 3) Assert on its fields—and now you have a real ID to work with
        assertEquals("AAA-111", saved.licencePlate)
        assertEquals("VIN-AAA",  saved.vehicleIdentificationNumber)
        assertNotNull(saved.id, "The database must have generated an ID")
    }


    // inside VehicleControllerIntegrationTest…

    @Test
    fun `getVehicle should return DTO when vehicle exists`() {
        // 1) Create via POST
        mockMvc.post(baseUrl) {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = sampleRequest   // cleaned JSON, no comments or extra props
        }.andExpect { status { isCreated() } }

        // 2) Grab the real ID
        val saved = vehicleRepository.findAll().first()
        val id = saved.id!!

        // 3) Now GET by real ID
        mockMvc.get("$baseUrl/$id") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id") { value(id.toString()) }
            jsonPath("$.licencePlate") { value("AAA-111") }
            jsonPath("$.model.manufacturer") { value("Honda") }
        }
    }

   /* @Test
    fun `updateVehicle should return 200 OK and actually persist changes`() {
        // 1) Seed with POST
        mockMvc.post(baseUrl) {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = sampleRequest
        }.andExpect { status { isCreated() } }

        // 2) Fetch the real ID
        val original = vehicleRepository.findAll().first()
        val id = original.id!!

        // 3) Perform the update (valid JSON, no comments or unknown props)
        val updateJson = """
    {
      "licencePlate": "AAA-999",
      "vehicleIdentificationNumber": "VIN-AAA",
      "model": {
        "model": "Civic",
        "manufacturer": "Honda",
        "modelYear": 2023,
        "segment": null,
        "numberOfDoors": 4,
        "seatingCapacity": 5,
        "luggageCapacity": 300,
        "category": "BASIC",
        "pricing": {
          "costPerDay": 55.0,
          "model": null
        },
        "vehicle": []
      },
      "technicalSpec": {
        "engineType": "DIESEL",
        "transmission": "AUTOMATIC",
        "driveTrain": "FWD",
        "motorDisplacement": 1600
      }
    }
    """.trimIndent()

        mockMvc.put("$baseUrl/$id") {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = updateJson
        }.andExpect {
            status { isOk() }
        }

        // 4) Reload from the repository and assert the fields changed
        val updated = vehicleRepository.findByIdOrNull(id)!!
        assertEquals("AAA-999", updated.licencePlate)
        assertEquals(2023, updated.model?.modelYear)
        assertEquals(55.0, updated.model?.pricing?.costPerDay)

        // 5) (Optional) verify via GET that the controller now returns the new values
        mockMvc.get("$baseUrl/$id") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            jsonPath("$.licencePlate")        { value("AAA-999") }
            jsonPath("$.model.modelYear")     { value(2023) }
            jsonPath("$.model.pricing.costPerDay") { value(55.0) }
        }
    }
*/
    @Test
    fun `should delete vehicle and return 204`() {
        // Seed
        mockMvc.post(baseUrl) {
            contentType = MediaType.APPLICATION_JSON
            accept = MediaType.APPLICATION_JSON
            content = sampleRequest
        }.andExpect { status { isCreated() } }

        val saved = vehicleRepository.findAll().first()
        val id = saved.id!!

        // Delete
        mockMvc.delete("$baseUrl/$id")
            .andExpect { status { isNoContent() } }

        // Verify gone
        assertFalse(vehicleRepository.findByIdOrNull(id) != null)
    }

    @Test
    fun `should return 404 when getting non-existing vehicle`() {
        val badId = UUID.randomUUID()
        mockMvc.get("$baseUrl/$badId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `should return 404 when deleting non-existing vehicle`() {
        val badId = UUID.randomUUID()
        mockMvc.delete("$baseUrl/$badId")
            .andExpect { status { isNotFound() } }
    }

    @Test
    fun `should return 400 when creating vehicle with missing required fields`() {
        // Only sending a null licencePlate triggers validation failure
        val invalidJson = """{ "licencePlate": null }"""
        mockMvc.post(baseUrl) {
            contentType = MediaType.APPLICATION_JSON
            content = invalidJson
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `should return 404 when updating non-existing vehicle`() {
        val badId = UUID.randomUUID()
        val updateJson = """
    {
      "licencePlate": "XXX-000",
      "vehicleIdentificationNumber": "VIN-XXX",
      "model": null,
      "technicalSpec": null
    }
    """.trimIndent()

        mockMvc.put("$baseUrl/$badId") {
            contentType = MediaType.APPLICATION_JSON
            content = updateJson
        }.andExpect { status { isNotFound() } }
    }

}
