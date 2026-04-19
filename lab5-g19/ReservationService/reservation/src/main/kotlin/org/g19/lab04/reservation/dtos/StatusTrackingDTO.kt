package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import java.time.LocalDateTime
import java.util.*

data class StatusTrackingDTO (
    @JsonProperty("status")
    var status: StatusTrackingEnum,
    @JsonProperty("kilometersTravelled")
    var kilometersTravelled: Double?= null,
    @JsonProperty("maintenance")
    var maintenance: MaintenanceDTO?= null,
    @JsonProperty("date")
    var date: LocalDateTime?= null,
    @JsonProperty("vehicle")
    var vehicle: UUID?= null
): EntityBaseId<UUID>()