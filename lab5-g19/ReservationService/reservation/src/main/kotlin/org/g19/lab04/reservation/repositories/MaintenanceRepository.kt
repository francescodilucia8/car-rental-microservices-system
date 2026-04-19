package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.MaintenanceEntity
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface MaintenanceRepository : JpaRepository<MaintenanceEntity, UUID>{

    @Query(
        " SELECT m " +
                "FROM MaintenanceEntity m " +
                "WHERE (:description IS NULL or m.description = :description) " +
                " AND (:isDone IS NULL or m.isDone = :isDone) " +
                " AND (m.statusTracking IN :statusTrackings)"
    )
    fun findMaintenances(
        @Param("description") description: String? = null,
        @Param("isDone") isDone: Boolean? = null,
        @Param("statusTrackings") statusTrackings: List<StatusTrackingEntity> = listOf()
    ): Collection<MaintenanceEntity>

    @Query(
        " SELECT m " +
                "FROM MaintenanceEntity m " +
                "WHERE m.id = :maintenanceId " +
                " AND (m.statusTracking IN :statusTrackings)"
    )
    fun findMaintenance(
        @Param("maintenanceId") maintenanceId: UUID,
        @Param("statusTrackings") statusTrackings: List<StatusTrackingEntity> = listOf()
    ): Optional<MaintenanceEntity>

}