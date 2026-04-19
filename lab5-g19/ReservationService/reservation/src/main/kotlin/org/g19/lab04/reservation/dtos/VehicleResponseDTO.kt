package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.jetbrains.annotations.NotNull
import java.util.UUID

data class VehicleResponseDTO(
    @JsonProperty("licencePlate")
    @field:NotNull
    val licencePlate: String?= null,
    @JsonProperty("vehicleIdentificationNumber")
    @field:NotNull
    val vehicleIdentificationNumber: String?= null,
    @JsonProperty("model")
    var model: ModelDTO?,
    @JsonProperty("technicalSpec")
    var technicalSpec: TechnicalSpecDTO?,
    @JsonProperty("statusTracking")
    var statusTracking: MutableSet<StatusTrackingDTO> = mutableSetOf(),
    @JsonProperty("additionalNotes")
    var additionalNotes: MutableSet<AdditionalNoteDTO> = mutableSetOf(),
    @JsonProperty("features")
    var features: MutableSet<FeatureDTO> = mutableSetOf(),
): EntityBaseId<UUID>()
