package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.FeatureDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidFeatureDataException
import java.util.UUID

data class Feature (
    var name: String? = null,
    var vehicle: Vehicle? = null
): EntityBaseId<UUID>(){
    fun toDto(): FeatureDTO {
        return FeatureDTO(
            name = this.name?: throw InvalidFeatureDataException("name should exist"),
            vehicle = this.vehicle?.id
        ).also { it.id = this.id }
    }
}