package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.MaintenanceDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import java.util.UUID

data class Maintenance(
    val description: String ? = null,
    val isDone: Boolean ? = null,
    val statusTracking: StatusTracking? = null
): EntityBaseId<UUID>(){
    fun toDto(): MaintenanceDTO {
        return  MaintenanceDTO(
            description = this.description,
            isDone = this.isDone
        ).also { it.id = this.id }
    }
}
