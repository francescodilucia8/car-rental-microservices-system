package org.g19.lab04.payments.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.payments.models.utils.ReservationStateEnum
import org.g19.lab04.reservation.dtos.utils.EntityBaseId
import java.util.UUID

data class ReservationStateDTO (
    @JsonProperty("state")
    val state : ReservationStateEnum,
    @JsonProperty("reservation_id")
    val reservation: UUID ?=null
): EntityBaseId<UUID>()