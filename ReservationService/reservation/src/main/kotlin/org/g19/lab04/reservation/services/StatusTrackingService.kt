package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.dtos.StatusTrackingDTO
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import java.time.LocalDateTime
import java.util.UUID

interface StatusTrackingService {
    fun getStatusTracking(id: UUID): StatusTrackingDTO

    fun getStatusTracking(
        status: StatusTrackingEnum? = null,
        kilometersTravelled: Double? = null,
        date: LocalDateTime? = null
    ): Collection<StatusTrackingDTO>

    fun addStatusTracking(statusTracking: StatusTrackingDTO, vehicle: VehicleEntity): StatusTrackingDTO

    fun updateStatusTracking(id: UUID, statusTracking: StatusTrackingDTO): StatusTrackingDTO

    fun addMaintenance(vehicle: VehicleEntity, dto: MaintenanceDTO): MaintenanceDTO?

    fun updateMaintenance(vehicle: VehicleEntity, maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO?

    fun getMaintenances(
        vehicle: VehicleEntity,
        description: String? = null,
        isDone: Boolean? = null,
        fromDate: LocalDateTime?=null,
        toDate: LocalDateTime?=null
    ): Collection<MaintenanceDTO>

    fun getMaintenance(
        vehicle: VehicleEntity,
        maintenanceId: UUID
    ): MaintenanceDTO
}