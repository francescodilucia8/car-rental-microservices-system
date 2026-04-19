package org.g19.lab04.payments.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Table
import org.g19.lab04.payments.entities.utils.EntityBaseId
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import java.time.Instant
import java.util.*

@Entity
@Table(name = "orders")
data class Order(
    @Enumerated(EnumType.STRING)
    var state: OrderStateEnum,

    @Column(name = "reservation_id", nullable = false)
    val reservationId: UUID,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "paypal_order_id", nullable = true, unique = true)
    var paypalOrderId: String? = null,

    @Column(name = "paypal_approval_link", nullable = false)
    var paypalApprovalLink: String,

    @Column(name = "currency", nullable = false)
    val currency: String,

    @Column(name = "amount", nullable = false)
    val amount: Double,

    @Column(name = "idempotency_key", nullable = true, unique = true)
    val idempotencyKey: String? = null
) : EntityBaseId<UUID>()
