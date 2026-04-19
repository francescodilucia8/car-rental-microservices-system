package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidStatusTrackingDataException
import org.g19.lab04.reservation.models.StatusTracking
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum.*
import java.lang.Boolean.TRUE
import java.time.LocalDateTime
import java.util.*


@Entity
data class StatusTrackingEntity(
    @Enumerated(EnumType.STRING)
    var status: StatusTrackingEnum,
    var kilometersTravelled: Double,
    var date: LocalDateTime,
    @ManyToOne(
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    @JoinColumn( name = "vehicle_id", referencedColumnName = "id" )
    var vehicle: VehicleEntity? = null,
    @OneToMany(
        mappedBy = "statusTracking",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var maintenances: MutableSet<MaintenanceEntity> = mutableSetOf(),
): EntityBaseId<UUID>(){
    companion object{
        fun getStatusTracking(status: StatusTracking, vehicle: VehicleEntity): StatusTrackingEntity {
            return StatusTrackingEntity(
                status = status.status ?: throw InvalidStatusTrackingDataException("status is mandatory"),
                kilometersTravelled = status.kilometersTravelled?: 0.0,
                date = LocalDateTime.now()
            ).also {
                it.vehicle = vehicle
            }
        }
    }
    fun checkAndSetToMaintenance(): Pair<Boolean, StatusTrackingEntity>{
        val maintenance = this.maintenances.find { it.isDone == TRUE }
        if(maintenance != null){
            this.status = UNDER_MAINTENANCE
            return (false to this)
        }
        return (true to this)
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}