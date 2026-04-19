package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.utils.VehicleIdDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import java.util.*

data class TechnicalSpecDTO(
    @JsonProperty("engineType")
    var engineType: EngineTypeEnum?,
    @JsonProperty("transmission")
    var transmission: TransmissionEnum?,
    @JsonProperty("driveTrain")
    var driveTrain: DriveTrainEnum?,
    @JsonProperty("motorDisplacement")
    var motorDisplacement: Int?,
    @JsonProperty("vehicle")
    var vehicle: VehicleIdDTO?
): EntityBaseId<UUID>()
