package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.g19.lab04.reservation.dtos.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidVehicleDataException
import java.util.UUID


data class Vehicle(
    val licencePlate: String?= null,
    val vehicleIdentificationNumber: String?= null,
    val statusTracking : MutableSet<StatusTracking> = mutableSetOf(),
    val additionalNotes: MutableSet<AdditionalNote> = mutableSetOf(),
    var features: MutableSet<Feature> = mutableSetOf(),
    var model: Model?= null,
    var technicalSpec: TechnicalSpec?= null
): EntityBaseId<UUID>(){
    fun toDto(): VehicleResponseDTO {
        return VehicleResponseDTO(
            licencePlate = this.licencePlate?: throw InvalidVehicleDataException("licencePlate should not be null"),
            vehicleIdentificationNumber = this.vehicleIdentificationNumber?: throw InvalidVehicleDataException("vehicleIdentificationNumber should not be null"),
            model = (this.model?: throw InvalidVehicleDataException("model should not be null") ).toDto(),
            technicalSpec = this.technicalSpec?.toDto(),
            statusTracking = this.statusTracking.mapTo(mutableSetOf()) { it.toDto() },
            additionalNotes = this.additionalNotes.mapTo(mutableSetOf()) { it.toDto() },
            features = this.features.mapTo(mutableSetOf()) { it.toDto() }
        ).also { it.id = this.id }
    }
}
