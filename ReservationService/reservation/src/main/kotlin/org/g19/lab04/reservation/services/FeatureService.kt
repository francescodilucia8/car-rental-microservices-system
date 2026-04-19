package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.FeatureDTO
import org.g19.lab04.reservation.entities.VehicleEntity
import java.util.UUID

interface FeatureService {
    fun getFeature(id: UUID): FeatureDTO

    fun getFeatures(
        name: String? = null,
    ): Collection<FeatureDTO>

    fun addFeature(featureDTO: FeatureDTO, vehicle: VehicleEntity): FeatureDTO

    fun updateFeature(id: UUID, featureDTO: FeatureDTO): FeatureDTO
}