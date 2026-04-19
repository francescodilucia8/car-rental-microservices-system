package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.dtos.VehicleRequestDto
import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDateTime
import java.util.UUID

interface VehicleService {
    fun getVehicle(id: UUID): VehicleResponseDTO

    fun getVehicles(
        model: String? = null,
        manufacturer: String? = null,
        engineTypeEnum: EngineTypeEnum? = null,
        transmissionEnum: TransmissionEnum? = null,
        driveTrainEnum: DriveTrainEnum? = null,
        motorDisplacementMin: Int? = null,
        motorDisplacementMax: Int? = null,
        status: StatusTrackingEnum? = null,
        kilometersTravelledMin: Double? = null,
        kilometersTravelledMax: Double? = null,
        statusDateMin: LocalDateTime? = null,
        statusDateMax: LocalDateTime? = null,
        note: String? = null,
        noteDateMin: LocalDateTime? = null,
        noteDateMax: LocalDateTime? = null,
    ): Collection<VehicleResponseDTO>

    fun getVehiclesWithPagination(
        model: String? = null,
        manufacturer: String? = null,
        engineTypeEnum: EngineTypeEnum? = null,
        transmissionEnum: TransmissionEnum? = null,
        driveTrainEnum: DriveTrainEnum? = null,
        motorDisplacementMin: Int? = null,
        motorDisplacementMax: Int? = null,
        status: StatusTrackingEnum? = null,
        kilometersTravelledMin: Double? = null,
        kilometersTravelledMax: Double? = null,
        statusDateMin: LocalDateTime? = null,
        statusDateMax: LocalDateTime? = null,
        note: String? = null,
        noteDateMin: LocalDateTime? = null,
        noteDateMax: LocalDateTime? = null,
        pageable: Pageable
    ): Page<VehicleResponseDTO>

    fun createVehicle(dto: VehicleRequestDto): VehicleResponseDTO

    fun updateVehicle(id: UUID, dto: VehicleRequestDto, reservation: ReservationEntity?=null): VehicleResponseDTO

    fun deleteVehicle(id: UUID)

    fun addMaintenance(id: UUID, dto: MaintenanceDTO): MaintenanceDTO?

    fun updateMaintenance(id: UUID, maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO?

    fun getMaintenances(
        id: UUID, description: String?=null,
        isDone: Boolean?=null,
        fromDate: LocalDateTime?=null,
        toDate: LocalDateTime?=null
    ): Collection<MaintenanceDTO>

    fun getMaintenance(id: UUID, maintenanceId: UUID): MaintenanceDTO

    fun addAdditionalNote(id: UUID, dto: AdditionalNoteDTO): AdditionalNoteDTO?
    fun getAdditionalNotes(id: UUID): Collection<AdditionalNoteDTO>

}