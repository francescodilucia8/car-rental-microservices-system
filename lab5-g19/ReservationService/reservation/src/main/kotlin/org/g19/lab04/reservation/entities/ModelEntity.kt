package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.Model
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import java.util.*

@Entity
@Table(name = "model",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["model", "manufacturer"])
    ]
)
data class ModelEntity(
    var model: String?,
    val manufacturer: String?,
    var modelYear: Int?,
    @Enumerated(EnumType.STRING)
    var segment: SegmentEnum?,
    var numberOfDoors: Int?,
    var seatingCapacity: Int?,
    var luggageCapacity: Int?,
    @Enumerated(EnumType.STRING)
    var category: CategoryEnum,
    @OneToOne(
        fetch = FetchType.LAZY
    )
    @JoinColumn(name = "pricing_id", referencedColumnName = "id")
    var pricing: PricingEntity? = null,
    @OneToMany(
        mappedBy = "model",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var vehicles: MutableSet<VehicleEntity> = mutableSetOf()
): EntityBaseId<UUID>(){
    companion object{
        fun getModel(model: Model): ModelEntity {
            return  ModelEntity(
                model = model.model,
                manufacturer = model.manufacturer,
                modelYear = model.modelYear,
                segment = model.segment,
                numberOfDoors = model.numberOfDoors,
                seatingCapacity = model.seatingCapacity,
                luggageCapacity = model.luggageCapacity,
                category = model.category?: throw InvalidModelDataException("Category is mandatory"),
            )
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}