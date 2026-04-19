package org.g19.lab04.payments.dtos

import java.math.BigDecimal
import java.util.*

data class CreateOrderDTO(
    val reservationId: UUID,
    val amount: BigDecimal,
    val currency: String,
    val idempotencyKey: String?
)