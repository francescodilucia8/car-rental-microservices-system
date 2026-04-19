package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable


interface ModelService {
    fun getModel(id: UUID): ModelDTO

    fun getModels(
        brand: String? = null,
        model: String? = null,
        modelYear: Int? = null,
        fromYear: Int? = null,
        toYear: Int? = null,
        segment: SegmentEnum? = null,
        numberOfDoors: Int? = null,
        seatingCapacity: Int? = null,
        luggageCapacity: Int? = null,
        category: CategoryEnum? = null,
        costPerDay: Double? = null,
    ): Collection<ModelDTO>

    fun getModelEntities(
        brand: String? = null,
        model: String? = null,
        modelYear: Int? = null,
        fromYear: Int? = null,
        toYear: Int? = null,
        segment: SegmentEnum? = null,
        numberOfDoors: Int? = null,
        seatingCapacity: Int? = null,
        luggageCapacity: Int? = null,
        category: CategoryEnum? = null,
        costPerDay: Double? = null,
    ): Collection<ModelEntity>

    fun getModelsWithPagination(
        brand: String? = null,
        model: String? = null,
        modelYear: Int? = null,
        fromYear: Int? = null,
        toYear: Int? = null,
        segment: SegmentEnum? = null,
        numberOfDoors: Int? = null,
        seatingCapacity: Int? = null,
        luggageCapacity: Int? = null,
        category: CategoryEnum? = null,
        costPerDay: Double? = null,
        pageable: Pageable
    ): Page<ModelDTO>

    fun createModel(dto: ModelDTO): ModelDTO

    fun updateModel(id: UUID, vehicle: VehicleEntity): ModelDTO

    fun updateModel(id: UUID, dto: ModelDTO): ModelDTO

    fun deleteModel(id: UUID)
    fun getModelEntity(id: UUID): ModelEntity
}