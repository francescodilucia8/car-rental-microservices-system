package org.g19.lab04.reservation.controllers
import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.repositories.ModelRepository
import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.*
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.util.*

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ModelRestTemplateIntegrationTest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var modelRepository: ModelRepository
    @Autowired
    lateinit var  vehicleRepository: VehicleRepository
    @Autowired
    lateinit var  pricingRepository: PrincingRepository

    @BeforeEach
    fun cleanDb() {
        vehicleRepository.deleteAll()
        pricingRepository.deleteAll()
        modelRepository.deleteAll()
    }

    @LocalServerPort
    var port: Int = 0

    fun getBaseUrl() = "http://localhost:$port/api/v1/models"

    @Test
    @Rollback
    @Transactional
    fun `GET all models should return 200 and empty content`() {
        val response: ResponseEntity<String> = restTemplate.getForEntity(getBaseUrl(), String::class.java)

        assert(response.statusCode == HttpStatus.OK)
        assert(response.body?.contains("\"content\":[]") ?: false)
    }

    @Test
    fun `GET model by ID should return 200 and correct model`() {
        val model = modelRepository.save(
            ModelEntity(
                model = "Civic",
                manufacturer = "Honda",
                modelYear = 2022,
                segment = SegmentEnum.COMPACT,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category = CategoryEnum.BASIC,
                pricing = null
            )
        )

        val response = restTemplate.getForEntity(
            "${getBaseUrl()}/${model.id}", String::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertTrue(response.body?.contains("Civic") == true)
    }

    @Test
    fun `POST new model should return 201 Created and model in body`() {
        val request = ModelDTO(
            model = "Accord",
            manufacturer = "Honda",
            modelYear = 2024,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 450,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 70.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )

        val response = restTemplate.postForEntity(getBaseUrl(), request, ModelDTO::class.java)

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertNotNull(response.body?.id)
        assertEquals("Accord", response.body?.model)
        assertEquals("Honda", response.body?.manufacturer)
        assertEquals(70.0, response.body?.pricing?.costPerDay)
    }

    @Test
    fun `PUT update model should return 200 OK and updated model`() {
        val model = modelRepository.save(
            ModelEntity(
                model = "CR-V",
                manufacturer = "Honda",
                modelYear = 2023,
                segment = SegmentEnum.SUV,
                numberOfDoors = 5,
                seatingCapacity = 5,
                luggageCapacity = 500,
                category = CategoryEnum.BASIC,
                pricing = null
            )
        )

        val updatedDto = ModelDTO(
            model = "CR-V",
            manufacturer = "Honda",
            modelYear = 2025,
            segment = SegmentEnum.SUV,
            numberOfDoors = 5,
            seatingCapacity = 7,
            luggageCapacity = 550,
            category = CategoryEnum.LUXURY,
            pricing = PricingDTO(costPerDay = 90.0, model = null),
            vehicle = mutableSetOf()
        )

        val request = HttpEntity(updatedDto)
        val response = restTemplate.exchange(
            "${getBaseUrl()}/${model.id}",
            HttpMethod.PUT,
            request,
            ModelDTO::class.java
        )

        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(2025, response.body?.modelYear)
        assertEquals(90.0, response.body?.pricing?.costPerDay)
        assertEquals(CategoryEnum.LUXURY, response.body?.category)
    }

    @Test
    fun `DELETE model should return 204 No Content`() {
        val model = modelRepository.save(
            ModelEntity(
                model = "Pilot",
                manufacturer = "Honda",
                modelYear = 2021,
                segment = SegmentEnum.SUV,
                numberOfDoors = 5,
                seatingCapacity = 7,
                luggageCapacity = 600,
                category = CategoryEnum.BASIC,
                pricing = null
            )
        )

        val deleteResponse = restTemplate.exchange(
            "${getBaseUrl()}/${model.id}",
            HttpMethod.DELETE,
            null,
            Void::class.java
        )

        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.statusCode)
        assertFalse(modelRepository.findById(model.id!!).isPresent)
    }

    @Test
    fun `GET non-existing model should return 404`() {
        val randomId = UUID.randomUUID()

        val response = restTemplate.getForEntity("${getBaseUrl()}/$randomId", String::class.java)

        assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
    }




}