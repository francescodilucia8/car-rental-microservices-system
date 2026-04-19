package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.entities.MaintenanceEntity
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.g19.lab04.reservation.exceptions.MaintenanceNotFoundException
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.repositories.MaintenanceRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class MaintenanceServiceImplTest {

    @Mock
    lateinit var repository: MaintenanceRepository

    @InjectMocks
    lateinit var maintenanceService: MaintenanceServiceImpl

    @Test
    fun `addMaintenance should save and return MaintenanceDTO`() {
        val statusTracking = StatusTrackingEntity(
            status = StatusTrackingEnum.AVAILABLE,
            kilometersTravelled = 1000.0,
            date = LocalDateTime.now()
        ).apply { id = UUID.randomUUID() }

        val dto = MaintenanceDTO(description = "Oil Change", isDone = false)

        whenever(repository.save(any<MaintenanceEntity>())).thenAnswer { invocation ->
            val savedEntity = invocation.getArgument<MaintenanceEntity>(0)
            savedEntity.id = UUID.randomUUID()
            savedEntity
        }

        val result = maintenanceService.addMaintenance(dto, statusTracking)

        assertNotNull(result.id)
        assertEquals("Oil Change", result.description)
        // assertEquals(false, result.isDone)
    }

    @Test
    fun `getMaintenances should return list of MaintenanceDTO`() {
        val statusTracking = StatusTrackingEntity(
            status = StatusTrackingEnum.UNDER_MAINTENANCE,
            kilometersTravelled = 5000.0,
            date = LocalDateTime.now()
        ).apply { id = UUID.randomUUID() }

        val entity = MaintenanceEntity("Brake Check", true, statusTracking).apply { id = UUID.randomUUID() }

        whenever(repository.findMaintenances(anyOrNull(), anyOrNull(), any())).thenReturn(listOf(entity))

        val results = maintenanceService.getMaintenances(null, null, listOf(statusTracking))

        assertEquals(1, results.size)
        val dto = results.first()
        assertEquals("Brake Check", dto.description)
        assertEquals(true, dto.isDone)
    }

    @Test
    fun `getMaintenance should return MaintenanceDTO when found`() {
        val statusTracking = StatusTrackingEntity(
            status = StatusTrackingEnum.RENTED,
            kilometersTravelled = 5000.0,
            date = LocalDateTime.now()
        ).apply { id = UUID.randomUUID() }

        val entity = MaintenanceEntity("Tire Rotation", false, statusTracking).apply { id = UUID.randomUUID() }

        whenever(repository.findMaintenance(any(), any())).thenReturn(Optional.of(entity))

        val result = maintenanceService.getMaintenance(listOf(statusTracking), entity.id!!)

        assertEquals("Tire Rotation", result.description)
        assertEquals(false, result.isDone)
    }

    @Test
    fun `getMaintenance should throw exception when not found`() {
        val statusTracking = StatusTrackingEntity(
            status = StatusTrackingEnum.UNDER_MAINTENANCE,
            kilometersTravelled = 5000.0,
            date = LocalDateTime.now()
        ).apply { id = UUID.randomUUID() }

        val maintenanceId = UUID.randomUUID()

        whenever(repository.findMaintenance(any(), any())).thenReturn(Optional.empty())

        val exception = assertThrows<MaintenanceNotFoundException> {
            maintenanceService.getMaintenance(listOf(statusTracking), maintenanceId)
        }

        assertEquals("Maintenance not found for id: $maintenanceId", exception.message)
    }

    @Test
    fun `updateMaintenance should update fields and return MaintenanceDTO`() {
        val id = UUID.randomUUID()
        val statusTracking = StatusTrackingEntity(
            status = StatusTrackingEnum.RENTED,
            kilometersTravelled = 5000.0,
            date = LocalDateTime.now()
        ).apply { this.id = UUID.randomUUID() }

        val existingEntity = MaintenanceEntity("Old Maintenance", false, statusTracking).apply { this.id = id }

        val updatedDTO = MaintenanceDTO(description = "Updated Maintenance", isDone = true)

        whenever(repository.findById(id)).thenReturn(Optional.of(existingEntity))
        whenever(repository.save(any<MaintenanceEntity>())).thenReturn(existingEntity.apply {
            description = "Updated Maintenance"
            isDone = true
        })

        val result = maintenanceService.updateMaintenance(id, updatedDTO)

        assertEquals(id, result.id)
        assertEquals("Updated Maintenance", result.description)
        assertEquals(true, result.isDone)
    }

    @Test
    fun `updateMaintenance should throw exception when maintenance not found`() {
        val id = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Test", isDone = true)

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<MaintenanceNotFoundException> {
            maintenanceService.updateMaintenance(id, dto)
        }

        assertEquals("no maintenance found for id: $id", exception.message)
    }
}
