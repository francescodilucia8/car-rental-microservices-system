package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.utils.EntityBaseId
import org.jetbrains.annotations.NotNull
import java.util.UUID

data class VehicleRequestDto (
    @JsonProperty("licencePlate")
    @field:NotNull
    val licencePlate: String?= null,
    @JsonProperty("vehicleIdentificationNumber")
    @field:NotNull
    val vehicleIdentificationNumber: String?= null,
    @JsonProperty("model")
    var model: ModelDTO?= null,
    @JsonProperty("technicalSpec")
    var technicalSpec: TechnicalSpecDTO?= null,
    @JsonProperty("statusTracking")
    val statusTracking: StatusTrackingDTO?= null,
    @JsonProperty("additionalNotes")
    val additionalNote: AdditionalNoteDTO?= null,
    @JsonProperty("features")
    var feature: FeatureDTO?= null
): EntityBaseId<UUID>()