package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.StatusTrackingDTO
import org.g19.lab04.reservation.exceptions.InvalidStatusTrackingDataException
import org.g19.lab04.reservation.models.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import java.time.LocalDateTime
import java.util.*

data class StatusTracking (
    var status: StatusTrackingEnum? = null,
    var kilometersTravelled: Double? = null,
    var maintenance: Maintenance? = null,
    var date: LocalDateTime? = null,
    var vehicle: Vehicle? = null
): EntityBaseId<UUID>(){
    fun toDto(): StatusTrackingDTO {
        return StatusTrackingDTO(
            status = this.status?: throw InvalidStatusTrackingDataException("status should exists"),
            kilometersTravelled = this.kilometersTravelled ?: throw InvalidStatusTrackingDataException("kilometersTravelled should exists"),
            maintenance = this.maintenance?.toDto(),
            date = this.date,
            vehicle = this.vehicle?.id
        ).also { it.id = this.id }
    }
}