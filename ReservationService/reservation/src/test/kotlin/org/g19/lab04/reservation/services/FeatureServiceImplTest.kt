package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.FeatureDTO
import org.g19.lab04.reservation.entities.FeatureEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidFeatureDataException
import org.g19.lab04.reservation.repositories.FeatureRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class FeatureServiceImplTest {

    @Mock
    lateinit var repository: FeatureRepository

    @InjectMocks
    lateinit var featureService: FeatureServiceImpl

    @Test
    fun `getFeature should return DTO when entity exists`() {
        val id = UUID.randomUUID()
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val entity = FeatureEntity("Air Conditioning", vehicle).apply { this.id = id }

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))

        val result = featureService.getFeature(id)

        assertEquals(id, result.id)
        assertEquals("Air Conditioning", result.name)
    }

    @Test
    fun `getFeature should throw exception when entity not found`() {
        val id = UUID.randomUUID()

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidFeatureDataException> {
            featureService.getFeature(id)
        }

        assertEquals("invalid id for feature note, id: $id", exception.message)
    }

    @Test
    fun `getFeatures should return list of DTOs`() {
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val entity = FeatureEntity("Air Conditioning", vehicle).apply { this.id = UUID.randomUUID() }

        whenever(repository.findFeatureByName(null)).thenReturn(listOf(entity))

        val results = featureService.getFeatures(null)

        assertEquals(1, results.size)
        val dto = results.first()
        assertEquals("Air Conditioning", dto.name)
    }

    @Test
    fun `addFeature should save and return new DTO`() {
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val dto = FeatureDTO("Bluetooth", vehicle.id)

        val entity = FeatureEntity("Bluetooth", vehicle).apply { this.id = UUID.randomUUID() }

        whenever(repository.save(any<FeatureEntity>())).thenReturn(entity)

        val result = featureService.addFeature(dto, vehicle)

        assertNotNull(result.id)
        assertEquals("Bluetooth", result.name)
    }

    @Test
    fun `updateFeature should update and return DTO`() {
        val id = UUID.randomUUID()
        val vehicle = VehicleEntity("ABC123", "VIN123456").apply { this.id = UUID.randomUUID() }
        val existingEntity = FeatureEntity("Old Feature", vehicle).apply { this.id = id }

        val updatedDTO = FeatureDTO("Updated Feature", vehicle.id)

        whenever(repository.findById(id)).thenReturn(Optional.of(existingEntity))
        whenever(repository.save(any<FeatureEntity>())).thenReturn(existingEntity.apply { name = "Updated Feature" })

        val result = featureService.updateFeature(id, updatedDTO)

        assertEquals(id, result.id)
        assertEquals("Updated Feature", result.name)
    }

    @Test
    fun `updateFeature should throw exception when entity not found`() {
        val id = UUID.randomUUID()
        val dto = FeatureDTO("Updated Feature", UUID.randomUUID())

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val exception = assertThrows<InvalidFeatureDataException> {
            featureService.updateFeature(id, dto)
        }

        assertEquals("invalid id for feature note, id: $id", exception.message)
    }
}
