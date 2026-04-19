package org.g19.lab04.reservation.models.utils

enum class ReservationStateEnum(
    val value: String
) {
    CREATED("created"),
    ACTIVE("active"),
    CLOSE("close")
}