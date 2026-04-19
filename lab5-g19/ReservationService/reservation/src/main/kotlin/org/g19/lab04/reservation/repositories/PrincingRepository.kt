package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.PricingEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface PrincingRepository : JpaRepository<PricingEntity, UUID> {

    @Query(
        "SELECT p FROM PricingEntity p WHERE :costPerDay IS NULL OR p.costPerDay = :costPerDay"
    )
    fun findPricing(
        @Param("costPerDay")costPerDay: Double? = null
    ): Collection<PricingEntity>
}