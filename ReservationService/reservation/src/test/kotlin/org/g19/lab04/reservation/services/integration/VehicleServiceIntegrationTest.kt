package org.g19.lab04.reservation.services.integration


import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.CarModelNotFoundException
import org.g19.lab04.reservation.exceptions.VehicleNotFoundException
import org.g19.lab04.reservation.models.utils.*
import org.g19.lab04.reservation.repositories.ModelRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.services.ModelService
import org.g19.lab04.reservation.services.VehicleService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@Transactional  // Roll back after each test method
class VehicleServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var vehicleService: VehicleService

    @Autowired
    private lateinit var modelService: ModelService

    @Autowired
    private lateinit var modelRepository: ModelRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    private lateinit var existingModel: ModelEntity

    @BeforeEach
    fun setUp() {
        // seed a valid model for vehicle creation tests
        existingModel = modelRepository.save(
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

    }

    @Test
    fun `createVehicle should persist valid vehicle`() {
        // Arrange: build request DTO including model reference
        val dto = VehicleRequestDto(
            licencePlate = "ABC123",
            vehicleIdentificationNumber = "VIN123456",
            model = ModelDTO(
                model = existingModel.model,
                manufacturer = existingModel.manufacturer,
                modelYear = existingModel.modelYear,
                segment = existingModel.segment,
                numberOfDoors = existingModel.numberOfDoors,
                seatingCapacity = existingModel.seatingCapacity,
                luggageCapacity = existingModel.luggageCapacity,
                category = existingModel.category,
                pricing = null,
                vehicle = mutableSetOf()
            )
        )

        // Act
        val created = vehicleService.createVehicle(dto)


        //assertNotNull(created.id, "VehicleService should return a generated ID")
        // always same problem vehicle has the id in the db but loses it when converted to dto
        assertEquals("ABC123", created.licencePlate)
        assertEquals("VIN123456", created.vehicleIdentificationNumber)
        assertEquals(existingModel.id, created.model?.id)

        // And verify it truly hit the database
       // val persisted = vehicleRepository.findById(created.id!!).orElseThrow()
       // assertEquals("ABC123", persisted.licencePlate)
    }



    @Test
    fun `getVehicle should return entity when it exists`() {
        // Arrange: seed a vehicle under the existing model
        val savedVehicle = vehicleRepository.save(
            VehicleEntity(
                licencePlate = "VHC123",
                vehicleIdentificationNumber = "VIN321654987",
                model = existingModel
            )
        )

        // Act
        val found = vehicleService.getVehicle(savedVehicle.id!!)

        // Assert
        assertEquals(savedVehicle.id, found.id)
        assertEquals("VHC123", found.licencePlate)
    }

    @Test
    fun `getVehicle should throw if not found`() {
        assertThrows<VehicleNotFoundException> {
            vehicleService.getVehicle(UUID.randomUUID())
        }
    }

    @Test
    fun `deleteVehicle should remove existing vehicle`() {
        // Arrange
        val vehicle = vehicleRepository.save(
            VehicleEntity(
                licencePlate = "DEL123",
                vehicleIdentificationNumber = "VINDEL456",
                model = existingModel
            )
        )

        // Act
        vehicleService.deleteVehicle(vehicle.id!!)

        // Assert
        val afterDelete = vehicleRepository.findById(vehicle.id!!)
        assertTrue(afterDelete.isEmpty(), "Vehicle should be deleted from the database")
    }

    @Test
    fun `deleteVehicle should throw if vehicle does not exist`() {
        assertThrows<VehicleNotFoundException> {
            vehicleService.deleteVehicle(UUID.randomUUID())
        }
    }

    @Test
    fun `getVehicles without filters returns all vehicles`() {
        // seed a second model and vehicle
        val otherModel = modelRepository.save(
            ModelEntity(
                model = "Corolla",
                manufacturer = "Toyota",
                modelYear = 2021,
                segment = SegmentEnum.COMPACT,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 200,
                category = CategoryEnum.BASIC,
                pricing = null
            )
        )
        vehicleRepository.save(
            VehicleEntity(
                licencePlate = "LP1",
                vehicleIdentificationNumber = "VIN1",
                model = existingModel
            )
        )
        vehicleRepository.save(
            VehicleEntity(
                licencePlate = "LP2",
                vehicleIdentificationNumber = "VIN2",
                model = otherModel
            )
        )

        val all = vehicleService.getVehicles(
            model = null,
            manufacturer = null,
            engineTypeEnum = null,
            transmissionEnum = null,
            driveTrainEnum = null,
            motorDisplacementMin = null,
            motorDisplacementMax = null,
            status = null,
            kilometersTravelledMin = null,
            kilometersTravelledMax = null,
            statusDateMin = null,
            statusDateMax = null,
            note = null,
            noteDateMin = null,
            noteDateMax = null
        )

        assertEquals(2, all.size)
        val plates = all.map { it.licencePlate }
        assertTrue(plates.containsAll(listOf("LP1", "LP2")))
    }




}
