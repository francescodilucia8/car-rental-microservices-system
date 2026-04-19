package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.PricingEntity
import java.util.UUID

interface PricingService {
    fun getPricing(id: UUID): PricingDTO

    fun getPricingEntity(id: UUID): PricingEntity?

    fun getPricing(
        costPerDay: Double?,
    ): Collection<PricingDTO>

    fun addPricing(dto: PricingDTO): PricingDTO

    fun updatePricing(id: UUID, dto: PricingDTO): PricingDTO
}