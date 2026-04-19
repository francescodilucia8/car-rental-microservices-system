package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.jetbrains.annotations.NotNull
import java.util.UUID

data class PricingDTO(
    @JsonProperty("costPerDay")
    var costPerDay: Double?,
    @JsonProperty("modelId")
    @field:NotNull
    var model: ModelDTO?
): EntityBaseId<UUID>()
