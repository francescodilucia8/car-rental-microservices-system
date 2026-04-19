package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import java.util.*

data class ModelDTO(
    @JsonProperty("model")
    val model: String?,
    @JsonProperty("manufacturer")
    val manufacturer: String?,
    @JsonProperty("modelYear")
    var modelYear: Int?,
    @JsonProperty("segment")
    var segment: SegmentEnum?,
    @JsonProperty("numberOfDoors")
    var numberOfDoors: Int?,
    @JsonProperty("seatingCapacity")
    var seatingCapacity: Int?,
    @JsonProperty("luggageCapacity")
    var luggageCapacity: Int?,
    @JsonProperty("category")
    var category: CategoryEnum?,
    @JsonProperty("pricing")
    var pricing: PricingDTO?,
    @JsonProperty("vehicle")
    var vehicle: MutableSet<UUID?>?
): EntityBaseId<UUID>()