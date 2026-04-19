package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.VehicleRequestDto
import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.PricingEntity
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.*
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.repositories.ModelRepository
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.repositories.TechnicalSpecRepository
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
class VehicleRestTemplateIntegrationTest : IntegrationTest() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Autowired
    lateinit var vehicleRepository: VehicleRepository
    @Autowired
    lateinit var modelRepository: ModelRepository
    @Autowired
    lateinit var pricingRepository: PrincingRepository
    @Autowired
    lateinit var technicalSpecRepository: TechnicalSpecRepository

    @LocalServerPort
    var port: Int = 0

    fun getBaseUrl() = "http://localhost:$port/api/v1/vehicles"

    @BeforeEach
    fun cleanDb() {
        vehicleRepository.deleteAll()
        technicalSpecRepository.deleteAll()
        pricingRepository.deleteAll()
        modelRepository.deleteAll()
    }

    private fun seedModel(): ModelEntity {
        // Insert a model so vehicles can refer to it
        return modelRepository.save(
            ModelEntity(
                model = "Civic",
                manufacturer = "Honda",
                modelYear = 2022,
                segment = SegmentEnum.COMPACT,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category = CategoryEnum.BASIC,
                pricing = pricingRepository.save(PricingDTO(costPerDay = 50.0, model = null).let {
                    PricingEntity(costPerDay = it.costPerDay)
                })
            )
        )
    }

    private fun seedTechnicalSpec(): TechnicalSpecEntity {
        return technicalSpecRepository.save(
            TechnicalSpecEntity(
                engineType = EngineTypeEnum.DIESEL,
                transmission = TransmissionEnum.AUTOMATIC,
                driveTrain = DriveTrainEnum.FWD,
                motorDisplacement = 1600
            )
        )
    }

    private fun makeRequestDto(modelId: UUID, techSpecId: UUID) = VehicleRequestDto(
        licencePlate = "AAA-111",
        vehicleIdentificationNumber = "VIN-AAA",
        model = ModelDTO(
            model = "Civic", manufacturer = "Honda", modelYear = 2022,
            segment = SegmentEnum.COMPACT, numberOfDoors = 4,
            seatingCapacity = 5, luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(costPerDay = 50.0, model = null),
            vehicle = mutableSetOf()
        ).apply { id = modelId },
        technicalSpec = TechnicalSpecDTO(
            engineType = EngineTypeEnum.DIESEL,
            transmission = TransmissionEnum.AUTOMATIC,
            driveTrain = DriveTrainEnum.FWD,
            motorDisplacement = 1600,
            vehicle = null
        ).apply { id = techSpecId }
    )

    @Test
    @Rollback
    @Transactional
    fun `GET all vehicles should return 200 and empty content`() {
        val response = restTemplate.getForEntity(getBaseUrl(), String::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)
        assertTrue(response.body?.contains("\"content\":[]") ?: false)
    }

   /* @Test
    fun `GET vehicle by ID should return 200 and correct vehicle`() {
        val m = seedModel()
        val ts = seedTechnicalSpec()
        // create one vehicle via repository directly
        val entity = vehicleRepository.save(
            VehicleEntity(
                licencePlate = "AAA-111",
                vehicleIdentificationNumber = "VIN-AAA",
                model = m,
                technicalSpec = ts
            )
        )

        val resp = restTemplate.getForEntity("${getBaseUrl()}/${entity.id}", VehicleResponseDTO::class.java)
        assertEquals(HttpStatus.OK, resp.statusCode)
        assertEquals("AAA-111", resp.body?.licencePlate)
        assertEquals("VIN-AAA", resp.body?.vehicleIdentificationNumber)
    }*/

    @Test
    fun `POST new vehicle should return 201 Created and vehicle in body`() {
        val m = seedModel()
        val ts = seedTechnicalSpec()
        val requestDto = makeRequestDto(m.id!!, ts.id!!)

        val response = restTemplate.postForEntity(getBaseUrl(), requestDto, VehicleResponseDTO::class.java)
        assertEquals(HttpStatus.CREATED, response.statusCode)
       // assertNotNull(response.body?.id)
        assertEquals("AAA-111", response.body?.licencePlate)
        assertEquals("VIN-AAA", response.body?.vehicleIdentificationNumber)
    }

  /*  @Test
    fun `PUT update vehicle should return 200 OK and updated vehicle`() {
        val m = seedModel()
        val ts = seedTechnicalSpec()
        // first create
        val created = restTemplate.postForEntity(getBaseUrl(), makeRequestDto(m.id!!, ts.id!!), VehicleResponseDTO::class.java)
        var id = created.body!!.id!!

        // now update JSON
        val updateDto = makeRequestDto(m.id!!, ts.id!!).copy(
            licencePlate = "AAA-999",
            model = ModelDTO(
                model = "Civic", manufacturer = "Honda", modelYear = 2022,
                segment = SegmentEnum.COMPACT, numberOfDoors = 4,
                seatingCapacity = 5, luggageCapacity = 300,
                category = CategoryEnum.BASIC,
                pricing = PricingDTO(55.0, null),
                vehicle = mutableSetOf()
            ).apply { id = m.id!! }
        )

        val request = HttpEntity(updateDto)
        val result = restTemplate.exchange(
            "${getBaseUrl()}/$id", HttpMethod.PUT, request, VehicleResponseDTO::class.java
        )
        assertEquals(HttpStatus.OK, result.statusCode)
        assertEquals("AAA-999", result.body?.licencePlate)
        assertEquals(55.0, result.body?.model?.pricing?.costPerDay)
    }*/

    /*@Test
    fun `DELETE vehicle should return 204 No Content`() {
        val m = seedModel()
        val ts = seedTechnicalSpec()
        val created = restTemplate.postForEntity(getBaseUrl(), makeRequestDto(m.id!!, ts.id!!), VehicleResponseDTO::class.java)
        val id = created.body!!.id!!

        val deleteResponse = restTemplate.exchange("${getBaseUrl()}/$id", HttpMethod.DELETE, null, Void::class.java)
        assertEquals(HttpStatus.NO_CONTENT, deleteResponse.statusCode)
        assertFalse(vehicleRepository.findById(id).isPresent)
    }*/

    @Test
    fun `GET non-existing vehicle should return 404`() {
        val badId = UUID.randomUUID()
        val resp = restTemplate.getForEntity("${getBaseUrl()}/$badId", String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, resp.statusCode)
    }

    @Test
    fun `DELETE non-existing vehicle should return 404`() {
        val badId = UUID.randomUUID()
        val resp = restTemplate.exchange("${getBaseUrl()}/$badId", HttpMethod.DELETE, null, String::class.java)
        assertEquals(HttpStatus.NOT_FOUND, resp.statusCode)
    }

    @Test
    fun `POST invalid vehicle should return 400 Bad Request`() {
        // missing licencePlate
        val invalidJson = """{"licencePlate":null}"""
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val resp = restTemplate.postForEntity(getBaseUrl(), HttpEntity(invalidJson, headers), String::class.java)
        assertEquals(HttpStatus.BAD_REQUEST, resp.statusCode)
    }
}
