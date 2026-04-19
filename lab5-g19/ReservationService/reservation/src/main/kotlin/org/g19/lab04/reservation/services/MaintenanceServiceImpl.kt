package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.entities.MaintenanceEntity
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.g19.lab04.reservation.exceptions.MaintenanceNotFoundException
import org.g19.lab04.reservation.models.Maintenance
import org.g19.lab04.reservation.repositories.MaintenanceRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class MaintenanceServiceImpl(
    @Autowired
    private val repository: MaintenanceRepository
) : MaintenanceService {

    @Transactional
    override fun addMaintenance(dto: MaintenanceDTO, statusTrackingEntity: StatusTrackingEntity): MaintenanceDTO {
        val model = MapperUtils.toModel(dto, Maintenance::class.java)
        val entity = MaintenanceEntity.getMaintenance(model, statusTrackingEntity)
        return MapperUtils.toModel(repository.save(entity).copy().also {
            it.statusTracking = StatusTrackingEntity(
                status = statusTrackingEntity.status,
                kilometersTravelled = statusTrackingEntity.kilometersTravelled,
                date = statusTrackingEntity.date
            )
            it.isDone = entity.isDone
            it.description = entity.description
            it.id = entity.id
        }, Maintenance::class.java).toDto()
    }

    override fun getMaintenances(
        description: String?,
        isDone: Boolean?,
        statusTrackings: List<StatusTrackingEntity>
    ): Collection<MaintenanceDTO> {
        return repository.findMaintenances(
            description = description,
            isDone = isDone,
            statusTrackings = statusTrackings
        ).map {
            MaintenanceDTO(
                isDone = it.isDone,
                description = it.description
            ).also { item -> item.id = it.id }
        }
    }

    override fun getMaintenance(statusTrackings: List<StatusTrackingEntity>, maintenanceId: UUID): MaintenanceDTO {
            val maintenance = repository.findMaintenance(
                maintenanceId = maintenanceId,
                statusTrackings = statusTrackings
            ).orElseThrow { throw MaintenanceNotFoundException("Maintenance not found for id: $maintenanceId") }
            return MaintenanceDTO(
                isDone = maintenance.isDone,
                description = maintenance.description
            ).also { it.id = maintenance.id }
    }

    @Transactional
    override fun updateMaintenance(maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO {
        val result = repository.save(repository
            .findById(maintenanceId)
            .orElseThrow { throw MaintenanceNotFoundException("no maintenance found for id: $maintenanceId") }
            .also {
                dto.description?.let { description ->
                    it.description = description
                }
                dto.isDone?.let { isDone ->
                    it.isDone = isDone
                }
            })
        return MaintenanceDTO(
            isDone = result.isDone,
            description = result.description
        ).also { it.id = result.id }
    }

}