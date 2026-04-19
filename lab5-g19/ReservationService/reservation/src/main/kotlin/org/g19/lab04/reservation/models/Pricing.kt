package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.PricingNotFoundException
import java.util.*

data class Pricing(
    var costPerDay: Double? =null,
    var model: Model? = null
): EntityBaseId<UUID>(){
    fun toDto(): PricingDTO {
        return PricingDTO(
            costPerDay = this.costPerDay?: throw PricingNotFoundException("costPerDay should exist"),
            model = this.model?.toDto()
        ).also { it.id = this.id }
    }
}
