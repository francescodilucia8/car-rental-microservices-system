package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.dtos.StatusTrackingDTO
import org.g19.lab04.reservation.entities.StatusTrackingEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidStatusTrackingDataException
import org.g19.lab04.reservation.models.StatusTracking
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum.*
import org.g19.lab04.reservation.repositories.StatusTrackingRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class StatusTrackingServiceImpl(
    @Autowired
    private val repository: StatusTrackingRepository,
    @Autowired
    private val maintenanceService: MaintenanceService
) : StatusTrackingService {

    private val logger = LoggerFactory.getLogger(StatusTrackingServiceImpl::class.java)

    override fun getStatusTracking(id: UUID): StatusTrackingDTO {
        val checkedEntity = repository.findById(id)
            .orElseThrow {
                logger.warn("No status found with id $id")
                throw InvalidStatusTrackingDataException("invalid id for status tracking, id: $id") }
            .checkAndSetToMaintenance()
        if(!checkedEntity.first){
            repository.save(checkedEntity.second)
        }
        return MapperUtils.toModel(
            checkedEntity,
            StatusTracking::class.java
        ).toDto()
    }

    override fun getStatusTracking(
        status: StatusTrackingEnum?,
        kilometersTravelled: Double?,
        date: LocalDateTime?
    ): Collection<StatusTrackingDTO> {
        logger.info("Getting status tracking with $status, kilometersTravelled: $kilometersTravelled and date: $date")
        var result = repository
            .findStatusTracking(
                status,
                kilometersTravelled,
                date
            )
        if(result.isEmpty()){
            result = repository.findAll()
        }
        return result.map { MapperUtils.toModel(
            it.also{
                it.vehicle = null
            },
            StatusTracking::class.java).toDto() }
    }

    @Transactional
    override fun addStatusTracking(statusTracking: StatusTrackingDTO, vehicle: VehicleEntity): StatusTrackingDTO {
        val model = StatusTracking(
            status = statusTracking.status,
            kilometersTravelled = statusTracking.kilometersTravelled,
            date = LocalDateTime.now()
        )
        val entity = StatusTrackingEntity.getStatusTracking(model, vehicle)
        val saved=repository.save(entity)
        logger.info("Added status tracking with id: ${saved.id}")
        return MapperUtils.toModel(
            saved.copy(
                vehicle = null
            ).also { it.id = saved.id },
            StatusTracking::class.java).toDto()
    }

    @Transactional
    override fun updateStatusTracking(id: UUID, statusTracking: StatusTrackingDTO): StatusTrackingDTO {
        val checkedEntity = repository.findById(id)
            .orElseThrow { throw InvalidStatusTrackingDataException("invalid id for status tracking, id: $id") }
            .checkAndSetToMaintenance()
        if(!checkedEntity.first){
            repository.save(checkedEntity.second)
            if(statusTracking.status != UNDER_MAINTENANCE){
                throw InvalidStatusTrackingDataException("State should not move to another until maintenance is finished")
            }
        }
        val entity = checkedEntity.second
        entity.status = statusTracking.status
        entity.kilometersTravelled = statusTracking.kilometersTravelled?: 0.0
        entity.date = LocalDateTime.now()
        val saved=repository.save(entity)
        logger.info("Updated status tracking with id: ${saved.id}")
        return MapperUtils.toModel(
            saved.copy(
                vehicle = null
            ).also { it.id = saved.id },
            StatusTracking::class.java
        ).toDto()
    }

    @Transactional
    override fun addMaintenance(vehicle: VehicleEntity, dto: MaintenanceDTO): MaintenanceDTO? {
        val statusTracking = addStatusTracking(
            StatusTrackingDTO(
                status = UNDER_MAINTENANCE,
                kilometersTravelled = vehicle.statusTracking.maxBy { it.date }.kilometersTravelled,
                date = LocalDateTime.now(),
                vehicle = vehicle.id
            ),
            vehicle
        )
        return maintenanceService.addMaintenance(
            dto,
            repository.findById(
                statusTracking.id?: throw InvalidStatusTrackingDataException("Status tracking id is null")
            ).orElseThrow { throw InvalidStatusTrackingDataException("Status tracking not found for id: ${statusTracking.id}") }
        )
    }

    override fun updateMaintenance(vehicle: VehicleEntity, maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO? {
        return maintenanceService.updateMaintenance(
            maintenanceId,
            dto
        )
    }

    override fun getMaintenances(
        vehicle: VehicleEntity,
        description: String?,
        isDone: Boolean?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Collection<MaintenanceDTO> {
        return maintenanceService
            .getMaintenances(
                statusTrackings = repository
                    .findStatusTracking(
                        vehicle = vehicle,
                        fromDate = fromDate,
                        toDate = toDate
                    ).filter {
                        it.status == UNDER_MAINTENANCE
                    },
                description = description,
                isDone = isDone
            )
    }

    override fun getMaintenance(vehicle: VehicleEntity, maintenanceId: UUID): MaintenanceDTO {
        return maintenanceService
            .getMaintenance(
                statusTrackings = repository
                    .findStatusTracking(
                        vehicle = vehicle
                    ).filter {
                        it.status == UNDER_MAINTENANCE
                    },
                maintenanceId = maintenanceId,
            )
    }


}