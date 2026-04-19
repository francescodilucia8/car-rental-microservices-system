package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.PricingEntity
import org.g19.lab04.reservation.exceptions.PricingNotFoundException
import org.g19.lab04.reservation.models.Pricing
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.utils.MapperUtils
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
class PricingServiceImplTest {

    @Mock
    lateinit var repository: PrincingRepository

    @InjectMocks
    lateinit var pricingService: PricingServiceImpl

    @Test
    fun `getPricing should return PricingDTO when entity exists`() {
        val pricingId = UUID.randomUUID()
        val entity = PricingEntity(costPerDay = 100.0).apply { id = pricingId }

        whenever(repository.findById(pricingId)).thenReturn(Optional.of(entity))

        val result = pricingService.getPricing(pricingId)

        assertEquals(pricingId, result.id)
        assertEquals(100.0, result.costPerDay)
    }

    @Test
    fun `getPricing should throw PricingNotFoundException when entity not found`() {
        val pricingId = UUID.randomUUID()

        whenever(repository.findById(pricingId)).thenReturn(Optional.empty())

        val exception = assertThrows<PricingNotFoundException> {
            pricingService.getPricing(pricingId)
        }

        assertEquals("invalid id for pricing note, id: $pricingId", exception.message)
    }

    @Test
    fun `getPricing by costPerDay should return list of PricingDTO`() {
        val entity = PricingEntity(costPerDay = 50.0).apply { id = UUID.randomUUID() }

        whenever(repository.findPricing(50.0)).thenReturn(listOf(entity))

        val results = pricingService.getPricing(50.0)

        assertEquals(1, results.size)
        val dto = results.first()
        assertEquals(entity.id, dto.id)
        assertEquals(50.0, dto.costPerDay)
    }

    @Test
    fun `addPricing should save and return new PricingDTO`() {
        val pricingDTO = PricingDTO(costPerDay = 75.0, model = null)
        val savedEntity = PricingEntity(costPerDay = 75.0).apply { id = UUID.randomUUID() }

        whenever(repository.save(any<PricingEntity>())).thenReturn(savedEntity)

        val result = pricingService.addPricing(pricingDTO)

        assertNotNull(result.id)
        assertEquals(75.0, result.costPerDay)
    }

    @Test
    fun `updatePricing should modify existing pricing and return updated DTO`() {
        val pricingId = UUID.randomUUID()
        val existingEntity = PricingEntity(costPerDay = 50.0).apply { id = pricingId }
        val updatedDTO = PricingDTO(costPerDay = 90.0, model = null)
        val updatedEntity = PricingEntity(costPerDay = 90.0).apply { id = pricingId }

        whenever(repository.findById(pricingId)).thenReturn(Optional.of(existingEntity))
        whenever(repository.save(any<PricingEntity>())).thenReturn(updatedEntity)

        val result = pricingService.updatePricing(pricingId, updatedDTO)

        assertEquals(pricingId, result.id)
        assertEquals(90.0, result.costPerDay)
    }

    @Test
    fun `updatePricing should throw exception when pricing not found`() {
        val pricingId = UUID.randomUUID()
        val pricingDTO = PricingDTO(costPerDay = 90.0, model = null)

        whenever(repository.findById(pricingId)).thenReturn(Optional.empty())

        val exception = assertThrows<PricingNotFoundException> {
            pricingService.updatePricing(pricingId, pricingDTO)
        }

        assertEquals("invalid id for pricing note, id: $pricingId", exception.message)
    }

    @Test
    fun `getPricingEntity should return entity when it exists`() {
        val pricingId = UUID.randomUUID()
        val entity = PricingEntity(costPerDay = 60.0).apply { id = pricingId }

        whenever(repository.findById(pricingId)).thenReturn(Optional.of(entity))

        val result = pricingService.getPricingEntity(pricingId)

        assertEquals(entity, result)
    }

    @Test
    fun `getPricingEntity should throw PricingNotFoundException when entity not found`() {
        val pricingId = UUID.randomUUID()

        whenever(repository.findById(pricingId)).thenReturn(Optional.empty())

        val exception = assertThrows<PricingNotFoundException> {
            pricingService.getPricingEntity(pricingId)
        }

        assertEquals("pricing not found, id: $pricingId", exception.message)
    }
}
