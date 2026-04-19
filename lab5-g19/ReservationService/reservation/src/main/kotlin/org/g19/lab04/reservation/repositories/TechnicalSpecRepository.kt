package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface TechnicalSpecRepository: JpaRepository<TechnicalSpecEntity, UUID> {

    @Query(
        "SELECT t " +
                "FROM TechnicalSpecEntity t " +
                "WHERE (:engineType IS NULL OR t.engineType = :engineType) " +
                "AND (:transmission IS NULL OR t.transmission = :transmission) " +
                "AND (:driveTrain IS NULL OR t.driveTrain = :driveTrain) " +
                "AND (:motorDisplacement IS NULL OR t.motorDisplacement = :motorDisplacement) " +
                "AND (:motorDisplacementMin IS NULL OR t.motorDisplacement >= :motorDisplacementMin) " +
                "AND (:motorDisplacementMax IS NULL OR t.motorDisplacement <= :motorDisplacementMax)"
    )
    fun findTechnicalSpec(
        @Param("engineType") engineType: EngineTypeEnum? = null,
        @Param("transmission") transmission: TransmissionEnum? = null,
        @Param("driveTrain") driveTrain: DriveTrainEnum? = null,
        @Param("motorDisplacement") motorDisplacement: Int? = null,
        @Param("motorDisplacementMin") motorDisplacementMin: Int? = null,
        @Param("motorDisplacementMax") motorDisplacementMax: Int? = null,
    ): Collection<TechnicalSpecEntity>
}