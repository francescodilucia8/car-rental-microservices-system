package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.dtos.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import java.util.UUID

data class ReservationStateDTO (
    @JsonProperty("state")
    val state : ReservationStateEnum,
    @JsonProperty("reservation")
    val reservation: UUID ?=null
): EntityBaseId<UUID>()