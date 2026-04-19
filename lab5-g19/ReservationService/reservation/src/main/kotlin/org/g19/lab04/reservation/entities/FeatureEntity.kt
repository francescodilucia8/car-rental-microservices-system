package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidFeatureDataException
import org.g19.lab04.reservation.models.Feature
import org.g19.lab04.reservation.entities.VehicleEntity
import java.util.*

@Entity
data class FeatureEntity (
    var name: String,
    @ManyToOne(
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    @JoinColumn( name = "vehicle_id", referencedColumnName = "id" )
    var vehicle: VehicleEntity? = null
): EntityBaseId<UUID>(){
    companion object{
        fun getFeature(model: Feature, vehicle: VehicleEntity): FeatureEntity {
            return FeatureEntity(
                name = model.name?: throw InvalidFeatureDataException("name is mandatory")
            ).also { it.vehicle = vehicle }
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}