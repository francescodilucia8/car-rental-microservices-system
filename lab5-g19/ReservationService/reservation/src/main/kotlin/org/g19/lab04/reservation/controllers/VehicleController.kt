package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.dtos.VehicleRequestDto
import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.services.VehicleService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.*
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.net.HttpURLConnection.HTTP_CREATED
import java.time.LocalDateTime
import java.util.UUID

@RestController
@RequestMapping("/api/v1/vehicles")
class VehicleController(
    @Autowired
    val service: VehicleService
) {

    @GetMapping
    //@PreAuthorize("permitAll()")
    fun getAllVehicles(
        @RequestParam model: String?,
        @RequestParam manufacturer: String?,
        @RequestParam engineTypeEnum: EngineTypeEnum?,
        @RequestParam transmissionEnum: TransmissionEnum?,
        @RequestParam driveTrainEnum: DriveTrainEnum?,
        @RequestParam motorDisplacementMin: Int?,
        @RequestParam motorDisplacementMax: Int?,
        @RequestParam status: StatusTrackingEnum?,
        @RequestParam kilometersTravelledMin: Double?,
        @RequestParam kilometersTravelledMax: Double?,
        @RequestParam statusDateMin: LocalDateTime?,
        @RequestParam statusDateMax: LocalDateTime?,
        @RequestParam note: String?,
        @RequestParam noteDateMin: LocalDateTime?,
        @RequestParam noteDateMax: LocalDateTime?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "model") sortBy: String
    ): ResponseEntity<Page<VehicleResponseDTO>> {
        val pageable = PageRequest.of(page, size, Sort.by(sortBy))

        return ok(
            service.getVehiclesWithPagination(
                model,
                manufacturer,
                engineTypeEnum,
                transmissionEnum,
                driveTrainEnum,
                motorDisplacementMin,
                motorDisplacementMax,
                status,
                kilometersTravelledMin,
                kilometersTravelledMax,
                statusDateMin,
                statusDateMax,
                note,
                noteDateMin,
                noteDateMax,
                pageable
            )
        )
    }

    @GetMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','FLEET_MANAGER','MANAGER')")
    fun getVehicle(
        @PathVariable vehicleId: UUID
    ): ResponseEntity<VehicleResponseDTO> {
        return ok(
            service.getVehicle(
                vehicleId
            )
        )
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun createVehicle(
        @RequestBody dto: VehicleRequestDto
    ): ResponseEntity<VehicleResponseDTO> {
        val createdVehicle = service.createVehicle(dto)
        return status(HTTP_CREATED)
            .header("Location", "/api/v1/vehicles/${createdVehicle.id}")
            .body(createdVehicle)
    }

    @PutMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun updateVehicle(
        @PathVariable vehicleId: UUID,
        @RequestBody dto: VehicleRequestDto
    ): ResponseEntity<VehicleResponseDTO> {
        return ok(
            service.updateVehicle(
                vehicleId,
                dto
            )
        )
    }

    @DeleteMapping("/{vehicleId}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun deleteVehicle(
        @PathVariable vehicleId: UUID
    ): ResponseEntity<Void> {
        service.deleteVehicle(
            vehicleId
        )
        return noContent().build()
    }

    @PostMapping("/{id}/maintenances")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun addMaintenance(
        @PathVariable id: UUID,
        @RequestBody dto: MaintenanceDTO
    ): ResponseEntity<MaintenanceDTO> {
        val created = service.addMaintenance(id, dto)
            ?: throw IllegalStateException("Maintenance could not be created")
        return status(HTTP_CREATED)
            .header("Location", "/api/v1/vehicles/$id/maintenances/${created.id}")
            .body(created)
    }

    @PutMapping("/{id}/maintenances/{maintenanceId}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun updateMaintenance(
        @PathVariable id: UUID,
        @PathVariable maintenanceId: UUID,
        @RequestBody dto: MaintenanceDTO
    ): ResponseEntity<MaintenanceDTO>{
        return ok(service.updateMaintenance(id, maintenanceId, dto))
    }

    @GetMapping("/{id}/maintenances/{maintenanceId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','FLEET_MANAGER','MANAGER')")
    fun getMaintenance(
        @PathVariable id: UUID,
        @PathVariable maintenanceId: UUID
    ): ResponseEntity<MaintenanceDTO>{
        return ok(service.getMaintenance(id, maintenanceId))
    }

    @GetMapping("/{id}/maintenances")
    @PreAuthorize("hasAnyRole('CUSTOMER','FLEET_MANAGER','MANAGER')")
    fun getMaintenances(
        @PathVariable id: UUID,
        @RequestParam description: String? = null,
        @RequestParam isDone: Boolean? = null,
        @RequestParam fromDate: LocalDateTime? = null,
        @RequestParam toDate: LocalDateTime? = null,
    ): ResponseEntity<Collection<MaintenanceDTO>>{
        return ok(service.getMaintenances(
            id,
            description,
            isDone,
            fromDate,
            toDate
        ))
    }

    @PostMapping("/{id}/notes")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'FLEET_MANAGER','MANAGER')")
    fun addAdditionalNote(
        @PathVariable id: UUID,
        @RequestBody dto: AdditionalNoteDTO
    ): ResponseEntity<AdditionalNoteDTO> {
        val created = service.addAdditionalNote(id, dto)
            ?: throw IllegalStateException("Maintenance could not be created")
        return status(HTTP_CREATED)
            .header("Location", "/api/v1/vehicles/$id/notes/${created.id}")
            .body(created)
    }

    @GetMapping("/{id}/notes")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'STAFF', 'FLEET_MANAGER','MANAGER')")
    fun getAdditionalNotes(
        @PathVariable id: UUID
    ): ResponseEntity<Collection<AdditionalNoteDTO>>{
        return ok(service.getAdditionalNotes(id))
    }

}