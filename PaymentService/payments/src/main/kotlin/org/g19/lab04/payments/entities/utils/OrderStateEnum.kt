package org.g19.lab04.payments.entities.utils

enum class OrderStateEnum(value: String) {
    CREATED("created"),
    AUTHORIZED("authorized"),
    CAPTURED("captured"),
    PAID("paid"),
    COMPLETED("completed"),
    VOIDED("voided"),
    CANCELLED("cancelled")
}