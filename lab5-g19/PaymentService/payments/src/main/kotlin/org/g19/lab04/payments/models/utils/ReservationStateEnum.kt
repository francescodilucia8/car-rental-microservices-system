package org.g19.lab04.payments.models.utils

enum class ReservationStateEnum(
    val value: String
) {
    CREATED("created"),
    ACTIVE("active"),
    PAID("paid"),
    PAYMENT_FAILED("payment_failed"),
    CLOSE("close")
}