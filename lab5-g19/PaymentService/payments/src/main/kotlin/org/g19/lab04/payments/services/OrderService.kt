package org.g19.lab04.payments.services

import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.dtos.CreateOrderResponseDTO
import org.g19.lab04.payments.dtos.OrderResponseDTO
import java.util.UUID

interface OrderService {
    fun createOrder(dto: CreateOrderDTO): CreateOrderResponseDTO
    fun getAllOrders(): List<OrderResponseDTO>
    fun getOrder(id: UUID): OrderResponseDTO
    fun captureOrder(id: UUID, token: String, payerId: String): OrderResponseDTO
    fun cancelOrder(id: UUID, token: String)
    fun captureOrderByPaypalId(paypalOrderId: String, payerId: String): OrderResponseDTO
    fun voidOrderByPaypalId(paypalOrderId: String): OrderResponseDTO
}