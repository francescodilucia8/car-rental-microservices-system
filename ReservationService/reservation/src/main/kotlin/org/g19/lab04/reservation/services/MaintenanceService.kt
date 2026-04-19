package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import java.util.*

interface MaintenanceService {

    fun addMaintenance(dto: MaintenanceDTO, statusTrackingEntity: StatusTrackingEntity): MaintenanceDTO

    fun getMaintenances(
        description: String? = null,
        isDone: Boolean? = null,
        statusTrackings: List<StatusTrackingEntity>
    ): Collection<MaintenanceDTO>

    fun getMaintenance(statusTrackings: List<StatusTrackingEntity>, maintenanceId: UUID): MaintenanceDTO

    fun updateMaintenance(maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO

}