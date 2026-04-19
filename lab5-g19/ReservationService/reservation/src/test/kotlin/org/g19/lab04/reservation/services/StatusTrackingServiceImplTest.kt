package org.g19.lab04.reservation.services

import jakarta.persistence.EntityNotFoundException
import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.dtos.StatusTrackingDTO
import org.g19.lab04.reservation.entities.MaintenanceEntity
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidStatusTrackingDataException
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.repositories.StatusTrackingRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.time.LocalDateTime
import java.util.*


@ExtendWith(MockitoExtension::class)
class StatusTrackingServiceImplTest {

    @Mock
    lateinit var repository: StatusTrackingRepository

    @Mock
    lateinit var maintenanceService: MaintenanceService

    @InjectMocks
    lateinit var statusTrackingService: StatusTrackingServiceImpl

    private fun createFakeVehicleEntity(): VehicleEntity {
        return VehicleEntity(
            licencePlate = "ABC123",
            vehicleIdentificationNumber = "VIN123456"
        ).apply { id = UUID.randomUUID() }
    }

    private fun createFakeStatusTrackingEntity(): StatusTrackingEntity {
        return StatusTrackingEntity(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = 1000.0,
            date = LocalDateTime.now()
        ).apply {
            id = UUID.randomUUID()
            maintenances = mutableSetOf()
        }
    }

    @Test
    fun `addStatusTracking should save and return StatusTrackingDTO`() {
        val vehicle = createFakeVehicleEntity()
        val dto = StatusTrackingDTO(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = 1200.0
        )

        whenever(repository.save(any<StatusTrackingEntity>())).thenAnswer { invocation ->
            invocation.getArgument<StatusTrackingEntity>(0).apply { id = UUID.randomUUID() }
        }

        val result = statusTrackingService.addStatusTracking(dto, vehicle)

        assertNotNull(result.id)
        assertEquals(StatusTrackingEnum.AVAILABLE, result.status)
    }

    /*@Test
    fun `getStatusTracking should return StatusTrackingDTO when found`() {
        // Arrange
        val id = UUID.randomUUID()

        val entity = StatusTrackingEntity(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = 1000.0,
            date = LocalDateTime.now()
        ).apply { this.id = id }

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))

        // Act
        val result = statusTrackingService.getStatusTracking(id)

        // Assert
        assertEquals(id, result.id)
        assertEquals(StatusTrackingEnum.AVAILABLE, result.status)
    }*/


    @Test
    fun `getStatusTracking should throw exception if not found`() {
        val id = UUID.randomUUID()

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidStatusTrackingDataException> {
            statusTrackingService.getStatusTracking(id)
        }

        assertEquals("invalid id for status tracking, id: $id", exception.message)
    }

    @Test
    fun `updateStatusTracking should update and return StatusTrackingDTO`() {
        val id = UUID.randomUUID()
        val entity = createFakeStatusTrackingEntity().apply { this.id = id }

        val updatedDTO = StatusTrackingDTO(
            status = StatusTrackingEnum.RENTED,
            kilometersTravelled = 1500.0
        )

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))
        whenever(repository.save(any<StatusTrackingEntity>())).thenAnswer { invocation ->
            invocation.getArgument<StatusTrackingEntity>(0)
        }

        val result = statusTrackingService.updateStatusTracking(id, updatedDTO)

        assertEquals(id, result.id)
        assertEquals(StatusTrackingEnum.RENTED, result.status)
        assertEquals(1500.0, result.kilometersTravelled)
    }

    @Test
    fun `updateStatusTracking should throw exception if not found`() {
        val id = UUID.randomUUID()
        val dto = StatusTrackingDTO(
            status = StatusTrackingEnum.RENTED,
            kilometersTravelled = 2000.0
        )

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidStatusTrackingDataException> {
            statusTrackingService.updateStatusTracking(id, dto)
        }

        assertEquals("invalid id for status tracking, id: $id", exception.message)
    }

    @Test
    fun `getStatusTracking with filters should return list of StatusTrackingDTO`() {
        val entity = createFakeStatusTrackingEntity()

        whenever(
            repository.findStatusTracking(
                anyOrNull(),
                anyOrNull(),
                anyOrNull(),
                anyOrNull(),
                anyOrNull(),
                anyOrNull()
            )
        )
            .thenReturn(listOf(entity))

        val results = statusTrackingService.getStatusTracking(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = 1200.0,
            date = LocalDateTime.now()
        )

        assertEquals(1, results.size)
        assertEquals(StatusTrackingEnum.AVAILABLE, results.first().status)
    }

    @Test
    fun `addMaintenance should add maintenance and return MaintenanceDTO`() {
        val vehicle = createFakeVehicleEntity().apply {
            val statusTracking = createFakeStatusTrackingEntity()
            statusTracking.vehicle = this
            this.statusTracking.add(statusTracking)
        }

        val maintenanceDto = MaintenanceDTO(description = "Engine check", isDone = false)

        val savedStatusTracking = createFakeStatusTrackingEntity().apply {
            id = UUID.randomUUID()
            this.vehicle = vehicle
        }

        // Mock repository.save(...) chiamato da addStatusTracking()
        whenever(repository.save(any<StatusTrackingEntity>())).thenReturn(savedStatusTracking)

        // Mock repository.findById(...) chiamato DOPO la creazione
        whenever(repository.findById(savedStatusTracking.id!!)).thenReturn(Optional.of(savedStatusTracking))

        // Mock MaintenanceService.addMaintenance
        whenever(maintenanceService.addMaintenance(any(), any())).thenReturn(maintenanceDto)

        val result = statusTrackingService.addMaintenance(vehicle, maintenanceDto)

        assertNotNull(result)
        assertEquals("Engine check", result?.description)
        assertEquals(false, result?.isDone)
    }


    @Test
    fun `updateMaintenance should update existing maintenance`() {
        val vehicle = createFakeVehicleEntity()
        val maintenanceId = UUID.randomUUID()
        val updatedDto = MaintenanceDTO(description = "Updated description", isDone = true)

        whenever(maintenanceService.updateMaintenance(maintenanceId, updatedDto)).thenReturn(updatedDto)

        val result = statusTrackingService.updateMaintenance(vehicle, maintenanceId, updatedDto)

        assertNotNull(result)
        assertEquals("Updated description", result?.description)
        assertEquals(true, result?.isDone)
    }

    @Test
    fun `addStatusTracking should set kilometersTravelled to 0 when null`() {
        val vehicle = createFakeVehicleEntity()
        val dto = StatusTrackingDTO(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = null
        )

        whenever(repository.save(any<StatusTrackingEntity>())).thenAnswer { invocation ->
            invocation.getArgument<StatusTrackingEntity>(0).apply { id = UUID.randomUUID() }
        }

        val result = statusTrackingService.addStatusTracking(dto, vehicle)

        assertNotNull(result.id)
        assertEquals(0.0, result.kilometersTravelled)
    }

    @Test
    fun `updateStatusTracking should throw when maintenance not finished`() {
        val id = UUID.randomUUID()
        val entity = createFakeStatusTrackingEntity().apply {
            this.id = id
            this.status = StatusTrackingEnum.AVAILABLE // di base
            this.maintenances.add(
                MaintenanceEntity(
                    description = "Maintenance in progress",
                    isDone = true,  // QUI importante: isDone = true
                    statusTracking = this
                ).apply { this.id = UUID.randomUUID() }
            )
        }

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))
        whenever(repository.save(any<StatusTrackingEntity>())).thenReturn(entity)

        val updatedDTO = StatusTrackingDTO(
            status = StatusTrackingEnum.RENTED, // Stato diverso da UNDER_MAINTENANCE
            kilometersTravelled = 1500.0
        )

        val exception = assertThrows<InvalidStatusTrackingDataException> {
            statusTrackingService.updateStatusTracking(id, updatedDTO)
        }

        assertEquals("State should not move to another until maintenance is finished", exception.message)
    }

    @Test
    fun `updateStatusTracking should throw InvalidStatusTrackingDataException when status tracking not found`() {
        val id = UUID.randomUUID()
        val updatedDTO = StatusTrackingDTO(
            status = StatusTrackingEnum.RENTED,
            kilometersTravelled = 1000.0
        )

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        assertThrows<InvalidStatusTrackingDataException> {
            statusTrackingService.updateStatusTracking(id, updatedDTO)
        }
    }


    @Test
    fun `getStatusTracking should throw InvalidStatusTrackingDataException when status tracking not found`() {
        val id = UUID.randomUUID()

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        assertThrows<InvalidStatusTrackingDataException> {
            statusTrackingService.getStatusTracking(id)
        }
    }


}