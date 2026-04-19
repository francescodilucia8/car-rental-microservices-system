package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import java.util.UUID

data class FeatureDTO (
    @JsonProperty("name")
    var name: String,
    @JsonProperty("vehicle")
    var vehicle: UUID?
): EntityBaseId<UUID>()