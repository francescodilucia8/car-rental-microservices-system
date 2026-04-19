package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.entities.AdditionalNoteEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidAddNoteException
import org.g19.lab04.reservation.repositories.AdditionalNoteRepository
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
class AdditionalNoteServiceImplTest {

    @Mock
    lateinit var repository: AdditionalNoteRepository

    @InjectMocks
    lateinit var additionalNoteService: AdditionalNoteServiceImpl

    @Test
    fun `getAdditionalNote should return DTO when entity exists`() {
        val id = UUID.randomUUID()
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val entity = AdditionalNoteEntity("Test Note", LocalDateTime.now(), vehicle).apply { this.id = id }

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))

        val result = additionalNoteService.getAdditionalNote(id)

        assertEquals(id, result.id)
        assertEquals("Test Note", result.note)
        assertEquals(vehicle.id, result.vehicle)
    }

    @Test
    fun `getAdditionalNote should throw exception when entity not found`() {
        val id = UUID.randomUUID()

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidAddNoteException> {
            additionalNoteService.getAdditionalNote(id)
        }

        assertEquals("invalid id for additional note, id: $id", exception.message)
    }

    @Test
    fun `getAdditionalNotes should return list of DTOs`() {
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val entity = AdditionalNoteEntity("Test Note", LocalDateTime.now(), vehicle).apply { this.id = UUID.randomUUID() }

        whenever(repository.findAll()).thenReturn(listOf(entity))

        val results = additionalNoteService.getAdditionalNotes(null, null, null, null)

        assertEquals(1, results.size)
        val dto = results.first()
        assertEquals(entity.note, dto.note)
        assertEquals(vehicle.id, dto.vehicle)
    }

    @Test
    fun `addAdditionalNote should save and return new DTO`() {
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { id = UUID.randomUUID() }
        val dto = AdditionalNoteDTO("New Note", null, vehicle.id)

        val entity = AdditionalNoteEntity("New Note", LocalDateTime.now(), vehicle).apply { id = UUID.randomUUID() }

        whenever(repository.save(any<AdditionalNoteEntity>())).thenReturn(entity)

        val result = additionalNoteService.addAdditionalNote(dto, vehicle)

        assertNotNull(result.id)
        assertEquals("New Note", result.note)
        assertEquals(vehicle.id, result.vehicle)
    }

    @Test
    fun `updateAdditionalNote should update and return DTO`() {
        val id = UUID.randomUUID()
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val existingEntity = AdditionalNoteEntity("Old Note", LocalDateTime.now(), vehicle).apply { this.id = id }

        val updatedEntity = AdditionalNoteEntity("Updated Note", LocalDateTime.now(), vehicle).apply { this.id = id }

        val updatedDTO = AdditionalNoteDTO("Updated Note", null, vehicle.id)

        whenever(repository.findById(id)).thenReturn(Optional.of(existingEntity))
        whenever(repository.save(any<AdditionalNoteEntity>())).thenReturn(updatedEntity)

        val result = additionalNoteService.updateAdditionalNote(id, updatedDTO)

        assertEquals(id, result.id)
        assertEquals("Updated Note", result.note)
        assertEquals(vehicle.id, result.vehicle)
    }

    @Test
    fun `updateAdditionalNote should throw exception when entity not found`() {
        val id = UUID.randomUUID()
        val dto = AdditionalNoteDTO("Updated Note", null, UUID.randomUUID())

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidAddNoteException> {
            additionalNoteService.updateAdditionalNote(id, dto)
        }

        assertEquals("invalid id for additional note, id: $id", exception.message)
    }
}
