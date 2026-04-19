package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.Model
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.repositories.ModelRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.g19.lab04.reservation.exceptions.CarModelNotFoundException
import org.g19.lab04.reservation.exceptions.DuplicateCarModelException
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import org.g19.lab04.reservation.exceptions.PricingNotFoundException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.PageImpl



@Service
class ModelServiceImpl(
    @Autowired
    private val repository: ModelRepository,
    @Autowired
    private val pricingService: PricingService
) : ModelService {

    private val logger: Logger = LoggerFactory.getLogger(ModelServiceImpl::class.java)

    override fun getModel(id: UUID): ModelDTO {
        return repository.findById(
            id
        ).orElseThrow {
            logger.warn("Model not found for ID: $id")
            throw CarModelNotFoundException("Model not found for ID: $id")
        }.let { entity ->
            ModelDTO(
                model = entity.model ?: throw InvalidModelDataException("Model name should not be null for entity with ID: $id"),
                manufacturer = entity.manufacturer ?: throw InvalidModelDataException("Manufacturer should not be null"),
                modelYear = entity.modelYear,
                segment = MapperUtils.toModel(entity.segment, SegmentEnum::class.java),
                numberOfDoors = entity.numberOfDoors,
                seatingCapacity = entity.seatingCapacity,
                luggageCapacity = entity.luggageCapacity,
                category = entity.category,
                pricing = PricingDTO(
                    costPerDay = entity.pricing?.costPerDay,
                    model = null
                ),
                vehicle = entity.vehicles.mapTo(mutableSetOf()) { it.id }
            ).also {
                it.id = entity.id
            }
        }
    }

    override fun getModels(
        brand: String?,
        model: String?, modelYear: Int?,
        fromYear: Int?, toYear: Int?,
        segment: SegmentEnum?,
        numberOfDoors: Int?, seatingCapacity: Int?,
        luggageCapacity: Int?, category: CategoryEnum?,
        costPerDay: Double?
    ): Collection<ModelDTO> {
        logger.info("Getting models for Brand: $brand, model: $model, modelYear: $modelYear...")
        var result = if (
            brand == null && model == null &&
            modelYear == null && fromYear == null &&
            toYear == null && segment == null &&
            numberOfDoors == null && seatingCapacity == null &&
            luggageCapacity == null && category == null &&
            costPerDay == null
        ) {
            repository.findAll()
        } else {
            repository
                .findModels(
                    model = model,
                    modelYear = modelYear, fromYear = fromYear,
                    toYear = toYear, segment = segment,
                    numberOfDoors = numberOfDoors, seatingCapacity = seatingCapacity,
                    luggageCapacity = luggageCapacity, category = category,
                )
        }
        if(costPerDay != null) {
            result = result.filter { it.pricing?.costPerDay == costPerDay || it.pricing == null }
        }
        return result
            .map { entity ->
                ModelDTO(
                    model = entity.model ?: throw InvalidModelDataException("Model should not be null"),
                    manufacturer = entity.manufacturer ?: throw InvalidModelDataException("Manufacturer should not be null"),
                    modelYear = entity.modelYear,
                    segment = MapperUtils.toModel(entity.segment, SegmentEnum::class.java),
                    numberOfDoors = entity.numberOfDoors,
                    seatingCapacity = entity.seatingCapacity,
                    luggageCapacity = entity.luggageCapacity,
                    category = entity.category,
                    pricing = PricingDTO(
                        costPerDay = entity.pricing?.costPerDay,
                        model = null
                    ),
                    vehicle = entity.vehicles.mapTo(mutableSetOf()) { it.id }).also {
                    it.id = entity.id
                }
            }
    }

    override fun getModelsWithPagination(
        brand: String?,
        model: String?, modelYear: Int?,
        fromYear: Int?, toYear: Int?,
        segment: SegmentEnum?,
        numberOfDoors: Int?, seatingCapacity: Int?,
        luggageCapacity: Int?, category: CategoryEnum?,
        costPerDay: Double?,
        pageable: Pageable
    ): Page<ModelDTO> {
        logger.info("Getting paginated models for Brand: $brand, model: $model, modelYear: $modelYear...")

        var result: Page<ModelEntity> = if (
            brand == null && model == null &&
            modelYear == null && fromYear == null &&
            toYear == null && segment == null &&
            numberOfDoors == null && seatingCapacity == null &&
            luggageCapacity == null && category == null &&
            costPerDay == null
        ) {
            repository.findAll(pageable)
        } else {
            repository.findModels(
                model=model,
                modelYear = modelYear,
                fromYear = fromYear,
                toYear = toYear,
                segment = segment,
                numberOfDoors = numberOfDoors,
                seatingCapacity = seatingCapacity,
                luggageCapacity = luggageCapacity,
                category = category,
                pageable = pageable
            )
        }

        // Apply additional filtering for costPerDay (manually)
        if (costPerDay != null) {
            val filtered = result.content.filter {
                it.pricing?.costPerDay == costPerDay || it.pricing == null
            }
            result = PageImpl(filtered, pageable, filtered.size.toLong())
        }

        return result.map { entity ->
            ModelDTO(
                model = entity.model ?: throw InvalidModelDataException("Model should not be null"),
                manufacturer = entity.manufacturer ?: throw InvalidModelDataException("Manufacturer should not be null"),
                modelYear = entity.modelYear,
                segment = MapperUtils.toModel(entity.segment, SegmentEnum::class.java),
                numberOfDoors = entity.numberOfDoors,
                seatingCapacity = entity.seatingCapacity,
                luggageCapacity = entity.luggageCapacity,
                category = entity.category,
                pricing = PricingDTO(
                    costPerDay = entity.pricing?.costPerDay,
                    model = null
                ),
                vehicle = entity.vehicles.mapTo(mutableSetOf()) { it.id }
            ).also {
                it.id = entity.id
            }
        }
    }



    override fun getModelEntities(
        brand: String?,
        model: String?,
        modelYear: Int?,
        fromYear: Int?,
        toYear: Int?,
        segment: SegmentEnum?,
        numberOfDoors: Int?,
        seatingCapacity: Int?,
        luggageCapacity: Int?,
        category: CategoryEnum?,
        costPerDay: Double?
    ): Collection<ModelEntity> {
        logger.info("Getting models for Brand: $brand, model: $model, modelYear: $modelYear...")
        var result = if (
            brand == null && model == null &&
            modelYear == null && fromYear == null &&
            toYear == null && segment == null &&
            numberOfDoors == null && seatingCapacity == null &&
            luggageCapacity == null && category == null &&
            costPerDay == null
        ) {
            repository.findAll()
        } else {
            repository
                .findModels(
                    model = model,
                    modelYear = modelYear, fromYear = fromYear,
                    toYear = toYear, segment = segment,
                    numberOfDoors = numberOfDoors, seatingCapacity = seatingCapacity,
                    luggageCapacity = luggageCapacity, category = category,
                )
        }
        if(costPerDay != null) {
            result = result.filter { it.pricing?.costPerDay == costPerDay || it.pricing == null }
        }
        return result
    }

    @Transactional
    override fun createModel(dto: ModelDTO): ModelDTO {
        dto.id?.let {
            throw InvalidModelDataException("ID should not be present when creating a new model.")
        }

        val manufacturer = dto.manufacturer ?: throw InvalidModelDataException("Manufacturer cannot be null")
        val modelName = dto.model ?: throw InvalidModelDataException("Model cannot be null")

        if (repository.existsByManufacturerAndModel(manufacturer, modelName)) {
            throw DuplicateCarModelException("A model with manufacturer '$manufacturer' and model '$modelName' already exists.")
        }

        val model = MapperUtils.toModel(dto, Model::class.java)
        val entity = ModelEntity.getModel(model)

        logger.info("Creating model: ${dto.model} by ${dto.manufacturer}")

        dto.pricing?.let {
            val pricingDTO = pricingService.addPricing(it)
            val pricingId = pricingDTO.id ?: throw PricingNotFoundException("Pricing ID must not be null after creation.")
            entity.pricing = pricingService.getPricingEntity(pricingId)
        }

        val saved = repository.save(entity)

        logger.info("Saved model: ${dto.model} by ${dto.manufacturer}")

        return MapperUtils.toModel(saved, Model::class.java).toDto()
    }


    override fun updateModel(id: UUID, vehicle: VehicleEntity): ModelDTO {
        return repository.findById(id).orElseThrow {
            logger.warn("Model with id $id not found")
            throw CarModelNotFoundException("Invalid ID for model note, id: $id")
        }.let {
            it.vehicles.add(vehicle)
            val saved = repository.save(it)
            logger.info("Added model with id ${saved.id} with vehicle ${saved.vehicles.size}")
            MapperUtils.toModel(saved, Model::class.java).toDto()
        }
    }

    @Transactional
    override fun updateModel(id: UUID, dto: ModelDTO): ModelDTO {
        val entity = repository.findById(id).orElseThrow {
            logger.warn("Attempted to update non-existing model: $id")
            throw CarModelNotFoundException("Invalid ID for model note, id: $id")
        }
        dto.model?.let { entity.model = it }
        dto.modelYear.let { entity.modelYear = it }
        dto.segment?.let { entity.segment = it }
        dto.numberOfDoors?.let { entity.numberOfDoors = it }
        dto.seatingCapacity?.let { entity.seatingCapacity = it }
        dto.luggageCapacity?.let { entity.luggageCapacity = it }
        dto.category?.let { entity.category = it }
        dto.pricing?.let {
            val pricingId = it.id
            if (pricingId == null) {
                pricingService.addPricing(it).let { pricingDTO ->
                    entity.pricing = pricingService
                        .getPricingEntity(pricingDTO.id ?: throw PricingNotFoundException("Pricing ID must not be null after creation."))
                }
            } else {
                pricingService.updatePricing(pricingId, it)
            }
        }
        val saved = repository.save(entity)
        logger.info("Updated model with ID: $id")

        return MapperUtils.toModel(saved.copy().also {
            it.vehicles = it.vehicles.map { item ->
                VehicleEntity(
                    licencePlate = item.licencePlate,
                    vehicleIdentificationNumber = item.vehicleIdentificationNumber
                )
            }.toMutableSet()
        }, Model::class.java).toDto()
    }

    @Transactional
    override fun deleteModel(id: UUID) {
        logger.info("Deleting model with ID: $id")

        val model = repository.findById(id).orElseThrow {
            logger.warn("Model with ID $id not found")
            CarModelNotFoundException("Model with ID $id not found")
        }

        repository.delete(model)
        logger.info("Model with ID $id deleted successfully")
    }


    override fun getModelEntity(id: UUID): ModelEntity {
        return repository.findById(id).orElseThrow {
            logger.warn("Model entity not found for ID: $id")
            throw CarModelNotFoundException("Invalid ID for model entity, id: $id")
        }
    }
}