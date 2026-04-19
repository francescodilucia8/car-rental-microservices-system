package org.g19.lab04.reservation.dtos

import org.g19.lab04.reservation.dtos.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import java.time.LocalDateTime
import java.util.UUID

data class ReservationDTO (
    val userId: UUID?,
    val reservationDate: LocalDateTime ?= LocalDateTime.now(),
    var expirationDate: LocalDateTime? = null,
    var isClosing: Boolean? = null,
    val cost: Double? = null,
    var vehicle: UUID?,
    var state: ReservationStateEnum? = null
): EntityBaseId<UUID>()