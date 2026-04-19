package org.g19.lab04.payments.repositories

import org.g19.lab04.payments.entities.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface OrderRepository: JpaRepository<Order, UUID>{
    fun findByPaypalOrderId(paypalOrderId: String): Order?

    fun findByReservationId(reservationId: UUID): Order?

    fun findByIdempotencyKey(idempotencyKey: String): Order?
}