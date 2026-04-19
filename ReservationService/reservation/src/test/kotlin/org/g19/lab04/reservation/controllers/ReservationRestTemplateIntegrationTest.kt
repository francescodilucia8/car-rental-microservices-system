package org.g19.lab04.reservation.controllers



import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.PricingEntity
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.repositories.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import java.time.LocalDateTime
import java.util.*
import kotlin.test.*

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ReservationRestTemplateIntegrationTest : IntegrationTest() {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var reservationRepository: ReservationRepository
    @Autowired
    private lateinit var stateRepository: ReservationStateRepository
    @Autowired
    private lateinit var vehicleRepository: VehicleRepository
    @Autowired
    private lateinit var techSpecRepository: TechnicalSpecRepository
    @Autowired
    private lateinit var modelRepository: ModelRepository
    @Autowired
    private lateinit var pricingRepository: PrincingRepository

    private fun baseUrl() = "http://localhost:$port/api/v1/reservations"

    @BeforeEach
    fun cleanDb() {
        // Must delete in order of FK dependencies
        stateRepository.deleteAll()
        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        techSpecRepository.deleteAll()
        pricingRepository.deleteAll()
        modelRepository.deleteAll()
    }

    private fun seedVehicle(): VehicleEntity {
        // 1) create model + pricing :contentReference[oaicite:0]{index=0}&#8203;:contentReference[oaicite:1]{index=1}
        val pricing = pricingRepository.save(
            PricingEntity(costPerDay = 42.0)
        )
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
                pricing = pricing
            )
        )
        // 2) create technical spec
        val spec = techSpecRepository.save(
            TechnicalSpecEntity(
                engineType = EngineTypeEnum.DIESEL, // placeholder
                transmission = TransmissionEnum.AUTOMATIC,
                driveTrain = DriveTrainEnum.FWD,
                motorDisplacement = 1500
            )
        )
        // 3) create vehicle
        return vehicleRepository.save(
            VehicleEntity(
                licencePlate = "ABC-123",
                vehicleIdentificationNumber = "VIN-ABC-123",
                model = model,
                technicalSpec = spec
            )
        )
    }

    @Test
    fun `GET all reservations should return 200 and empty content`() {
        val response: ResponseEntity<String> = restTemplate.getForEntity(baseUrl(), String::class.java)
        assertEquals(HttpStatus.OK, response.statusCode)
        assertTrue(response.body?.contains("\"content\":[]") == true)
    }

}
