package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import java.util.UUID

interface TechnicalSpecService {
    fun getTechnicalSpec(id: UUID): TechnicalSpecDTO?
    fun getTechnicalSpecEntity(id: UUID): TechnicalSpecEntity

    fun getTechnicalSpecs(
        engineType: EngineTypeEnum? = null,
        transmission: TransmissionEnum? = null,
        driveTrain: DriveTrainEnum? = null,
        motorDisplacement: Int? = null,
        motorDisplacementMin: Int? = null,
        motorDisplacementMax: Int? = null,
    ): Collection<TechnicalSpecDTO>

    fun createTechnicalSpec(dto: TechnicalSpecDTO): TechnicalSpecDTO

    fun updateTechnicalSpec(id: UUID, dto: TechnicalSpecDTO): TechnicalSpecDTO
}