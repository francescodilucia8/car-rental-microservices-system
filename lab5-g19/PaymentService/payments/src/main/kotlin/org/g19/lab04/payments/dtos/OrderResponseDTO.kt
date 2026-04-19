package org.g19.lab04.payments.dtos

import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID


data class OrderResponseDTO(
    val id: UUID,
    val reservationId: UUID,
    val state: OrderStateEnum,
    val paypalOrderId: String? = null,
    val amount: BigDecimal,
    val currency: String,
    val createdAt: Instant,
    val idempotencyKey: String?,
    val approvalLink: String
) {
    companion object {
        /**
         * Builds DTO starting from Order
         */
        fun fromEntity(order: Order): OrderResponseDTO = OrderResponseDTO(
            id = order.id!!,
            reservationId = order.reservationId,
            state = order.state,
            paypalOrderId = order.paypalOrderId,
            amount = BigDecimal.valueOf(order.amount),
            currency = order.currency,
            createdAt = order.createdAt,
            idempotencyKey = order.idempotencyKey,
            approvalLink = order.paypalApprovalLink
        )
    }
}