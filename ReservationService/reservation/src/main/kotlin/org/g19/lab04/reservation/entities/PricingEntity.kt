package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidPricingDataException
import org.g19.lab04.reservation.models.Pricing
import java.util.*

@Entity
data class PricingEntity(
    var costPerDay: Double?,
    @OneToOne(
        mappedBy = "pricing",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var model: ModelEntity? = null
): EntityBaseId<UUID>(){
    companion object{
        fun getPricing(pricing: Pricing): PricingEntity {
            return PricingEntity(
                costPerDay = pricing.costPerDay?: throw InvalidPricingDataException("costPerDay is mandatory")
            )
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}
