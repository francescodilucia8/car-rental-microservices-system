package org.g19.lab04.reservation.models

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.dtos.utils.VehicleIdDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.utils.MapperUtils
import java.util.*

data class TechnicalSpec(
    @JsonProperty("engineType")
    var engineType: EngineTypeEnum?= null,
    @JsonProperty("transmission")
    var transmission: TransmissionEnum?= null,
    @JsonProperty("driveTrain")
    var driveTrain: DriveTrainEnum?= null,
    @JsonProperty("motorDisplacement")
    var motorDisplacement: Int?= null,
    @JsonProperty("vehicle")
    var vehicle: Vehicle?= null
): EntityBaseId<UUID>(){
    fun toDto(): TechnicalSpecDTO {
        return TechnicalSpecDTO(
            engineType = this.engineType ,
            transmission = this.transmission,
            driveTrain = this.driveTrain,
            motorDisplacement = this.motorDisplacement,
            vehicle = this.vehicle?.let { MapperUtils.toModel(it.id, VehicleIdDTO::class.java) }
        ).also { it.id = this.id }
    }
}
