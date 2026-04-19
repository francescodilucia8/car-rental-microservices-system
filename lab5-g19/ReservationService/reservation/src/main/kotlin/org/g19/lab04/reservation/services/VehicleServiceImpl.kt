package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.models.Vehicle
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.entities.*
import org.g19.lab04.reservation.exceptions.*
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class VehicleServiceImpl(
    @Autowired
    private val repository: VehicleRepository,
    @Autowired
    private val modelService: ModelService,
    @Autowired
    private val technicalSpecService: TechnicalSpecService,
    @Autowired
    private val statusTrackingService: StatusTrackingService,
    @Autowired
    private val additionalNoteService: AdditionalNoteService,
    @Autowired
    private val featureService: FeatureService
) : VehicleService {

    private val logger: Logger = LoggerFactory.getLogger(VehicleServiceImpl::class.java)

    private fun getDeepestMessage(ex: Throwable?): String? {
        var cause = ex
        while (cause?.cause != null) {
            cause = cause.cause
        }
        return cause?.message
    }

    override fun getVehicle(id: UUID): VehicleResponseDTO {
        logger.info("Retrieving vehicle with id: $id")
        return MapperUtils.toModel(
            repository
                .findById(
                    id
                ).orElseThrow {
                    logger.warn("Could not find vehicle with id: $id")
                    throw VehicleNotFoundException("Could not find vehicle with id: $id")
                }.also {
                    it.statusTracking = it.statusTracking.mapTo(mutableSetOf()) { statusTracking ->
                        StatusTrackingEntity(
                            status = MapperUtils.toModel(statusTracking.status, StatusTrackingEnum::class.java),
                            kilometersTravelled = statusTracking.kilometersTravelled,
                            date = statusTracking.date
                        )
                    }
                    it.features = it.features.mapTo(mutableSetOf()) { feature ->
                        FeatureEntity(
                            name = feature.name
                        )
                    }
                    it.additionalNotes = it.additionalNotes.mapTo(mutableSetOf()) { additionalNote ->
                        AdditionalNoteEntity(
                            note = additionalNote.note,
                            date = additionalNote.date
                        )
                    }
                    it.technicalSpec = TechnicalSpecEntity(
                        engineType = MapperUtils.toModel(it.technicalSpec?.engineType, EngineTypeEnum::class.java),
                        transmission = MapperUtils.toModel(
                            it.technicalSpec?.transmission,
                            TransmissionEnum::class.java
                        ),
                        driveTrain = MapperUtils.toModel(it.technicalSpec?.driveTrain, DriveTrainEnum::class.java),
                        motorDisplacement = it.technicalSpec?.motorDisplacement
                    )
                    it.model = ModelEntity(
                        manufacturer = it.model?.manufacturer,
                        modelYear = it.model?.modelYear,
                        segment = it.model?.segment,
                        numberOfDoors = it.model?.numberOfDoors,
                        seatingCapacity = it.model?.seatingCapacity,
                        luggageCapacity = it.model?.luggageCapacity,
                        category = it.model?.category ?: throw InvalidModelDataException("Category should not be null"),
                        pricing = PricingEntity(
                            costPerDay = it.model?.pricing?.costPerDay,
                        ),
                        model = it.model?.model
                    ).also { entity ->
                        entity.id = (it.model ?: throw CarModelNotFoundException("Model id should not be null")).id
                    }
                },
            Vehicle::class.java
        ).toDto()
    }


    override fun getVehicles(
        model: String?,
        manufacturer: String?,
        engineTypeEnum: EngineTypeEnum?,
        transmissionEnum: TransmissionEnum?,
        driveTrainEnum: DriveTrainEnum?,
        motorDisplacementMin: Int?,
        motorDisplacementMax: Int?,
        status: StatusTrackingEnum?,
        kilometersTravelledMin: Double?,
        kilometersTravelledMax: Double?,
        statusDateMin: LocalDateTime?,
        statusDateMax: LocalDateTime?,
        note: String?,
        noteDateMin: LocalDateTime?,
        noteDateMax: LocalDateTime?,
    ): Collection<VehicleResponseDTO> {
        logger.info("Retrieving list of vehicles with applied filters")
        return if (
            model == null &&
            manufacturer == null &&
            engineTypeEnum == null &&
            transmissionEnum == null &&
            driveTrainEnum == null &&
            motorDisplacementMin == null &&
            motorDisplacementMax == null &&
            status == null &&
            kilometersTravelledMin == null &&
            kilometersTravelledMax == null &&
            statusDateMin == null &&
            statusDateMax == null &&
            note == null &&
            noteDateMin == null &&
            noteDateMax == null

        ) {
            repository.findAll()
        } else {
            repository
                .findVehicles(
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
                    noteDateMax
                )
        }.map {
            MapperUtils.toModel(
                it.also {
                    it.statusTracking = it.statusTracking.mapTo(mutableSetOf()) { statusTracking ->
                        StatusTrackingEntity(
                            status = MapperUtils.toModel(statusTracking.status, StatusTrackingEnum::class.java),
                            kilometersTravelled = statusTracking.kilometersTravelled,
                            date = statusTracking.date
                        )
                    }
                    it.features = it.features.mapTo(mutableSetOf()) { feature ->
                        FeatureEntity(
                            name = feature.name
                        )
                    }
                    it.additionalNotes = it.additionalNotes.mapTo(mutableSetOf()) { additionalNote ->
                        AdditionalNoteEntity(
                            note = additionalNote.note,
                            date = additionalNote.date
                        )
                    }
                    it.technicalSpec = TechnicalSpecEntity(
                        engineType = MapperUtils.toModel(it.technicalSpec?.engineType, EngineTypeEnum::class.java),
                        transmission = MapperUtils.toModel(
                            it.technicalSpec?.transmission,
                            TransmissionEnum::class.java
                        ),
                        driveTrain = MapperUtils.toModel(it.technicalSpec?.driveTrain, DriveTrainEnum::class.java),
                        motorDisplacement = it.technicalSpec?.motorDisplacement
                    )
                    it.model = ModelEntity(
                        manufacturer = it.model?.manufacturer,
                        modelYear = it.model?.modelYear,
                        segment = it.model?.segment,
                        numberOfDoors = it.model?.numberOfDoors,
                        seatingCapacity = it.model?.seatingCapacity,
                        luggageCapacity = it.model?.luggageCapacity,
                        category = it.model?.category ?: throw InvalidModelDataException("Category should not be null"),
                        pricing = PricingEntity(
                            costPerDay = it.model?.pricing?.costPerDay,
                        ),
                        model = it.model?.model
                    ).also { entity ->
                        entity.id = (it.model ?: throw CarModelNotFoundException("Model id should not be null")).id
                    }
                },
                Vehicle::class.java
            ).toDto()
        }

    }

    override fun getVehiclesWithPagination(
        model: String?,
        manufacturer: String?,
        engineTypeEnum: EngineTypeEnum?,
        transmissionEnum: TransmissionEnum?,
        driveTrainEnum: DriveTrainEnum?,
        motorDisplacementMin: Int?,
        motorDisplacementMax: Int?,
        status: StatusTrackingEnum?,
        kilometersTravelledMin: Double?,
        kilometersTravelledMax: Double?,
        statusDateMin: LocalDateTime?,
        statusDateMax: LocalDateTime?,
        note: String?,
        noteDateMin: LocalDateTime?,
        noteDateMax: LocalDateTime?,
        pageable: Pageable
    ): Page<VehicleResponseDTO> {
        logger.info("Retrieving paginated list of vehicles with applied filters")
        return if (
            model == null &&
            manufacturer == null &&
            engineTypeEnum == null &&
            transmissionEnum == null &&
            driveTrainEnum == null &&
            motorDisplacementMin == null &&
            motorDisplacementMax == null &&
            status == null &&
            kilometersTravelledMin == null &&
            kilometersTravelledMax == null &&
            statusDateMin == null &&
            statusDateMax == null &&
            note == null &&
            noteDateMin == null &&
            noteDateMax == null

        ) {
            repository.findAll(pageable)
        } else {
            repository
                .findVehicles(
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
        }.map {
            MapperUtils.toModel(
                it.also {
                    it.reservations = mutableListOf(
                        ReservationEntity(
                            userId = it.reservations.firstOrNull()?.userId,
                            reservationDate = it.reservations.firstOrNull()?.reservationDate,
                            expirationDate = it.reservations.firstOrNull()?.expirationDate,
                        )
                    )

                    it.statusTracking = it.statusTracking.mapTo(mutableSetOf()) { statusTracking ->
                        StatusTrackingEntity(
                            status = MapperUtils.toModel(statusTracking.status, StatusTrackingEnum::class.java),
                            kilometersTravelled = statusTracking.kilometersTravelled,
                            date = statusTracking.date
                        )
                    }
                    it.features = it.features.mapTo(mutableSetOf()) { feature ->
                        FeatureEntity(
                            name = feature.name
                        )
                    }
                    it.additionalNotes = it.additionalNotes.mapTo(mutableSetOf()) { additionalNote ->
                        AdditionalNoteEntity(
                            note = additionalNote.note,
                            date = additionalNote.date
                        )
                    }
                    it.technicalSpec = TechnicalSpecEntity(
                        engineType = MapperUtils.toModel(it.technicalSpec?.engineType, EngineTypeEnum::class.java),
                        transmission = MapperUtils.toModel(
                            it.technicalSpec?.transmission,
                            TransmissionEnum::class.java
                        ),
                        driveTrain = MapperUtils.toModel(it.technicalSpec?.driveTrain, DriveTrainEnum::class.java),
                        motorDisplacement = it.technicalSpec?.motorDisplacement
                    )
                    it.model = ModelEntity(
                        manufacturer = it.model?.manufacturer,
                        modelYear = it.model?.modelYear,
                        segment = it.model?.segment,
                        numberOfDoors = it.model?.numberOfDoors,
                        seatingCapacity = it.model?.seatingCapacity,
                        luggageCapacity = it.model?.luggageCapacity,
                        category = it.model?.category ?: throw InvalidModelDataException("Category should not be null"),
                        pricing = PricingEntity(
                            costPerDay = it.model?.pricing?.costPerDay,
                        ),
                        model = it.model?.model
                    ).also { entity ->
                        entity.id = (it.model ?: throw CarModelNotFoundException("Model id should not be null")).id
                    }
                },
                Vehicle::class.java
            ).toDto()
        }

    }

    @Transactional
    override fun createVehicle(dto: VehicleRequestDto): VehicleResponseDTO {
        try {
            logger.info("Creating vehicle with id: ${dto.id}")
            val entity = VehicleEntity.getVehicle(
                MapperUtils.toModel(dto, Vehicle::class.java)
            )

            if (repository.existsByLicencePlateOrVehicleIdentificationNumber(dto.licencePlate, dto.vehicleIdentificationNumber)) {
                throw DuplicateVehicleConflictException("Vehicle with this licence plate or VIN already exists")
            }

            val savedEntity = repository.save(entity)
            logger.info("Vehicle created successfully with id: ${savedEntity.id}")


            dto.technicalSpec?.let {
                val technicalSpecId = it.id
                if (technicalSpecId != null) {
                    technicalSpecService.updateTechnicalSpec(technicalSpecId, it)
                } else {
                    technicalSpecService
                        .createTechnicalSpec(
                            it
                        ).let { technicalSpecDto ->
                            entity.technicalSpec = technicalSpecService
                                .getTechnicalSpecEntity(
                                    technicalSpecDto.id
                                        ?: throw InvalidModelDataException("TechnicalSpec ID must not be null after creation.")
                                )
                            repository.save(savedEntity)
                        }
                }
            }

            (dto.model ?: throw InvalidModelDataException("Vehicle must be linked to a car model.")).let {
                val modelId = it.id
                val models = modelService.getModelEntities(
                    model = it.model,
                    category = it.category
                )
                if (modelId != null) {
                    val model = modelService.getModelEntity(modelId)
                    savedEntity.model = model
                } else {
                    if(models.isNotEmpty()){
                        models.first().let { model ->
                            savedEntity.model = model
                        }
                    }else{
                        modelService
                            .createModel(
                                it
                            ).let { modelDto ->
                                entity.model = modelService
                                    .getModelEntity(
                                        modelDto.id ?: throw InvalidModelDataException("Model ID must not be null after creation.")
                                    )
                            }
                    }
                }
                repository.save(savedEntity)
            }

            statusTrackingService
                .addStatusTracking(
                    StatusTrackingDTO(
                        status = StatusTrackingEnum.AVAILABLE,
                        kilometersTravelled = 0.0,
                        date = LocalDateTime.now(),
                        vehicle = dto.id
                    ),
                    savedEntity
                )

            dto.additionalNote?.let {
                additionalNoteService
                    .addAdditionalNote(
                        AdditionalNoteDTO(
                            note = it.note,
                            date = LocalDateTime.now(),
                            vehicle = dto.id
                        ),
                        savedEntity
                    )
            }

            dto.feature?.let {
                featureService
                    .addFeature(
                        FeatureDTO(
                            name = it.name,
                            vehicle = dto.id
                        ),
                        savedEntity
                    )
            }

            return MapperUtils.toModel(
                repository
                    .findById(savedEntity.id ?: throw InvalidModelDataException("Model ID must not be null after creation."))
                    .orElseThrow { VehicleNotFoundException("Vehicle not found.") }.copy().also {
                        it.reservations = mutableListOf( ReservationEntity(
                            userId = it.reservations.firstOrNull()?.userId,
                            reservationDate = it.reservations.firstOrNull()?.reservationDate,
                            expirationDate = it.reservations.firstOrNull()?.expirationDate,
                        ))
                        it.statusTracking = it.statusTracking.mapTo(mutableSetOf()) { statusTracking ->
                            StatusTrackingEntity(
                                status = MapperUtils.toModel(statusTracking.status, StatusTrackingEnum::class.java),
                                kilometersTravelled = statusTracking.kilometersTravelled,
                                date = statusTracking.date
                            )
                        }
                        it.features = it.features.mapTo(mutableSetOf()) { feature ->
                            FeatureEntity(
                                name = feature.name
                            )
                        }
                        it.additionalNotes = it.additionalNotes.mapTo(mutableSetOf()) { additionalNote ->
                            AdditionalNoteEntity(
                                note = additionalNote.note,
                                date = additionalNote.date
                            )
                        }
                        it.technicalSpec = TechnicalSpecEntity(
                            engineType = MapperUtils.toModel(it.technicalSpec?.engineType, EngineTypeEnum::class.java),
                            transmission = MapperUtils.toModel(
                                it.technicalSpec?.transmission,
                                TransmissionEnum::class.java
                            ),
                            driveTrain = MapperUtils.toModel(it.technicalSpec?.driveTrain, DriveTrainEnum::class.java),
                            motorDisplacement = it.technicalSpec?.motorDisplacement
                        )
                        it.model = ModelEntity(
                            manufacturer = it.model?.manufacturer,
                            modelYear = it.model?.modelYear,
                            segment = it.model?.segment,
                            numberOfDoors = it.model?.numberOfDoors,
                            seatingCapacity = it.model?.seatingCapacity,
                            luggageCapacity = it.model?.luggageCapacity,
                            category = it.model?.category ?: throw InvalidModelDataException("Category should not be null"),
                            pricing = PricingEntity(
                                costPerDay = it.model?.pricing?.costPerDay,
                            ),
                            model = it.model?.model
                        ).also { entity ->
                            entity.id = (it.model ?: throw CarModelNotFoundException("Model id should not be null")).id
                        }
                    },
                Vehicle::class.java
            ).toDto()
        } catch (ex: Exception) {
            val deepMessage = getDeepestMessage(ex) ?: "Unknown error"
            logger.error("Error during vehicle creation: $deepMessage", ex)

            if (deepMessage.contains("uk9c5jdagr1ukr1n0dn0wtct2b0") ||
                deepMessage.contains("duplicate key", ignoreCase = true)) {
                throw DuplicateVehicleConflictException("Vehicle already exists in database.")
            }

            throw ex
        }
    }

    @Transactional
    override fun updateVehicle(id: UUID, dto: VehicleRequestDto, reservation: ReservationEntity?): VehicleResponseDTO {
        logger.info("Updating vehicle with id: $id")

        val existingEntity = repository.findById(
            id
        ).orElseThrow { VehicleNotFoundException("Vehicle not found.") }

        reservation?.let{
            existingEntity.reservations = mutableListOf(it)
            repository.save(existingEntity)
        }

        dto.technicalSpec?.let {
            val technicalSpecId = it.id
            if (technicalSpecId != null) {
                technicalSpecService.updateTechnicalSpec(technicalSpecId, it)
            } else {
                technicalSpecService.createTechnicalSpec(it).let { technicalSpecDto ->
                    existingEntity.technicalSpec = technicalSpecService
                        .getTechnicalSpecEntity(
                            technicalSpecDto.id ?: throw InvalidModelDataException("Model ID must not be null after creation.")
                        )
                    repository.save(existingEntity)
                }
            }
        }

        dto.statusTracking?.let {
            val statusTrackingId = it.id
            if (statusTrackingId != null) {
                statusTrackingService.updateStatusTracking(statusTrackingId, it)
            } else {
                statusTrackingService.addStatusTracking(it, existingEntity)
            }
        }

        dto.additionalNote?.let {
            val additionalNoteId = it.id
            if (additionalNoteId != null) {
                additionalNoteService.updateAdditionalNote(additionalNoteId, it)
            } else {
                additionalNoteService.addAdditionalNote(it, existingEntity)
            }
        }

        dto.feature?.let {
            val featureId = it.id
            if (featureId != null) {
                featureService.updateFeature(featureId, it)
            } else {
                featureService.addFeature(it, existingEntity)
            }
        }

        dto.model?.let {
            val modelId = it.id
            val models = modelService.getModelEntities(
                model = it.model,
                category = it.category
            )
            if (modelId != null) {
                val model = modelService.getModelEntity(modelId)
                existingEntity.model = model
            } else {
                if(models.isNotEmpty()){
                    models.first().let { model ->
                        existingEntity.model = model
                    }
                }else{
                    modelService
                        .createModel(
                            it
                        ).let { modelDto ->
                            existingEntity.model = modelService
                                .getModelEntity(
                                    modelDto.id ?: throw InvalidModelDataException("Model ID must not be null after creation.")
                                )
                        }
                }
            }
            repository.save(existingEntity)
        }

        val result = MapperUtils.toModel(
            existingEntity.copy().also {
                it.reservations = mutableListOf( ReservationEntity(
                    userId = it.reservations.firstOrNull()?.userId,
                    reservationDate = it.reservations.firstOrNull()?.reservationDate,
                    expirationDate = it.reservations.firstOrNull()?.expirationDate,
                ))
                it.statusTracking = it.statusTracking.mapTo(mutableSetOf()) { statusTracking ->
                    StatusTrackingEntity(
                        status = MapperUtils.toModel(statusTracking.status, StatusTrackingEnum::class.java),
                        kilometersTravelled = statusTracking.kilometersTravelled,
                        date = statusTracking.date
                    )
                }
                it.features = it.features.mapTo(mutableSetOf()) { feature ->
                    FeatureEntity(
                        name = feature.name
                    )
                }
                it.additionalNotes = it.additionalNotes.mapTo(mutableSetOf()) { additionalNote ->
                    AdditionalNoteEntity(
                        note = additionalNote.note,
                        date = additionalNote.date
                    )
                }
                it.technicalSpec = TechnicalSpecEntity(
                    engineType = MapperUtils.toModel(it.technicalSpec?.engineType, EngineTypeEnum::class.java),
                    transmission = MapperUtils.toModel(it.technicalSpec?.transmission, TransmissionEnum::class.java),
                    driveTrain = MapperUtils.toModel(it.technicalSpec?.driveTrain, DriveTrainEnum::class.java),
                    motorDisplacement = it.technicalSpec?.motorDisplacement
                )
                it.model = ModelEntity(
                    manufacturer = it.model?.manufacturer,
                    modelYear = it.model?.modelYear,
                    segment = it.model?.segment,
                    numberOfDoors = it.model?.numberOfDoors,
                    seatingCapacity = it.model?.seatingCapacity,
                    luggageCapacity = it.model?.luggageCapacity,
                    category = it.model?.category ?: throw InvalidModelDataException("Category should not be null"),
                    pricing = PricingEntity(
                        costPerDay = it.model?.pricing?.costPerDay,
                    ),
                    model = it.model?.model
                ).also { entity ->
                    entity.id = (it.model ?: throw CarModelNotFoundException("Model id should not be null")).id
                }
            },
            Vehicle::class.java
        ).toDto()

        logger.info("Vehicle updated successfully with id: $id")
        return result
    }

    @Transactional
    override fun deleteVehicle(id: UUID) {
        logger.info("Deleting vehicle with id: $id")

        val vehicle = repository.findById(id).orElseThrow {
            logger.warn("Vehicle with id $id not found")
            VehicleNotFoundException("Vehicle with id $id not found")
        }

        repository.delete(vehicle)
        logger.info("Vehicle deleted successfully with id: $id")
    }


    override fun addMaintenance(id: UUID, dto: MaintenanceDTO): MaintenanceDTO? {
        return statusTrackingService.addMaintenance(
            repository.findById(id).orElseThrow { VehicleNotFoundException("Vehicle not found.") },
            dto
        )
    }

    override fun updateMaintenance(id: UUID, maintenanceId: UUID, dto: MaintenanceDTO): MaintenanceDTO {
        val vehicle = repository.findById(id)
            .orElseThrow { VehicleNotFoundException("Vehicle not found.") }

        val result = statusTrackingService.updateMaintenance(vehicle, maintenanceId, dto)
            ?: throw MaintenanceNotFoundException("Maintenance with ID $maintenanceId not found for vehicle $id")

        dto.isDone?.let {
            if (it) {
                statusTrackingService.addStatusTracking(
                    StatusTrackingDTO(
                        status = StatusTrackingEnum.AVAILABLE,
                        kilometersTravelled = 0.0,
                        date = LocalDateTime.now(),
                        vehicle = dto.id
                    ),
                    vehicle
                )
            }
        }

        return result
    }

    override fun getMaintenances(
        id: UUID,
        description: String?,
        isDone: Boolean?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Collection<MaintenanceDTO> {
        return statusTrackingService
            .getMaintenances(
                vehicle = repository.findById(id).orElseThrow { VehicleNotFoundException("Vehicle not found.") },
                description = description,
                isDone = isDone,
                fromDate = fromDate,
                toDate = toDate
            )
    }

    override fun getMaintenance(id: UUID, maintenanceId: UUID): MaintenanceDTO {
        return statusTrackingService
            .getMaintenance(
                vehicle = repository.findById(id).orElseThrow { VehicleNotFoundException("Vehicle not found.") },
                maintenanceId = maintenanceId,
            )
    }

    override fun addAdditionalNote(id: UUID, dto: AdditionalNoteDTO): AdditionalNoteDTO? {
        return additionalNoteService.addAdditionalNote(
            dto,
            repository.findById(id).orElseThrow { VehicleNotFoundException("Vehicle not found.") }
        )
    }

    override fun getAdditionalNotes(id: UUID): Collection<AdditionalNoteDTO> {
        return additionalNoteService.getAdditionalNotes(
            vehicle = repository.findById(id).orElseThrow { VehicleNotFoundException("Vehicle not found.") }.id
        )
    }

}