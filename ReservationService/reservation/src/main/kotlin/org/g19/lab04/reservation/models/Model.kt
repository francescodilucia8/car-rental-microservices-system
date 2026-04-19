package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import java.util.*

data class Model(
    val model: String?= null,
    val manufacturer: String?= null,
    var modelYear: Int? = null,
    var segment: SegmentEnum? = null,
    var numberOfDoors: Int? = null,
    var seatingCapacity: Int? = null,
    var luggageCapacity: Int? = null,
    var category: CategoryEnum? = null,
    var pricing: Pricing? = null,
    var vehicle: MutableSet<Vehicle>? = mutableSetOf()
): EntityBaseId<UUID>(){
    fun toDto(): ModelDTO {
        return ModelDTO(
            model = this.model?: throw InvalidModelDataException("Model should exists"),
            manufacturer = this.manufacturer?: throw InvalidModelDataException("Manufacturer should exists"),
            modelYear = this.modelYear,
            segment = this.segment,
            numberOfDoors = this.numberOfDoors,
            seatingCapacity = this.seatingCapacity,
            luggageCapacity = this.luggageCapacity,
            category = this.category?: throw InvalidModelDataException("Category should exists"),
            pricing = PricingDTO(
                costPerDay = this.pricing?.costPerDay,
                model = this.pricing?.model?.toDto()
            ),
            vehicle = this.vehicle?.mapTo(mutableSetOf()){it.id?: throw InvalidModelDataException("Id should exists") }
        ).also {
            it.id = this.id
        }
    }
}