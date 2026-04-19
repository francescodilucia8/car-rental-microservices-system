package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface StatusTrackingRepository: JpaRepository<StatusTrackingEntity, UUID> {

    @Query(
        "SELECT s FROM StatusTrackingEntity s " +
                "WHERE (COALESCE(:status, s.status) = s.status) " +
                "AND (COALESCE(:kilometersTravelled, s.kilometersTravelled) = s.kilometersTravelled) " +
                "AND (COALESCE(:date, s.date) = s.date) " +
                "AND (COALESCE(:fromDate, s.date) <= s.date) " +
                "AND (COALESCE(:toDate, s.date) >= s.date) " +
                "AND :vehicle = s.vehicle"
    )
    fun findStatusTracking(
        @Param("status") status: StatusTrackingEnum? = null,
        @Param("kilometersTravelled") kilometersTravelled: Double? = null,
        @Param("date") date: LocalDateTime? = null,
        @Param("fromDate") fromDate: LocalDateTime? = null,
        @Param("toDate") toDate: LocalDateTime? = null,
        @Param("vehicle") vehicle: VehicleEntity? = null
    ): Collection<StatusTrackingEntity>

}