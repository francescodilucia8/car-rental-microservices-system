package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import org.g19.lab04.reservation.models.Maintenance
import java.util.*

@Entity
data class MaintenanceEntity(
    var description: String,
    var isDone: Boolean,
    @ManyToOne(
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    @JoinColumn( name = "status_tracking_id", referencedColumnName = "id" )
    var statusTracking: StatusTrackingEntity? = null
): EntityBaseId<UUID>(){
    companion object{
        fun getMaintenance(model: Maintenance, statusTracking: StatusTrackingEntity?): MaintenanceEntity {
            return MaintenanceEntity(
                description = model.description?: throw InvalidModelDataException("Description is mandatory"),
                isDone = false
            ).also { it.statusTracking = statusTracking }
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}