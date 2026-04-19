package org.g19.lab04.payments.services

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.transaction.Transactional
import org.g19.lab04.payments.config.ReservationServiceClient
import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.dtos.CreateOrderResponseDTO
import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.OutboxEvent
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.exceptions.PaymentProcessingException
import org.g19.lab04.payments.exceptions.ReservationNotFoundException
import org.g19.lab04.payments.repositories.OrderRepository
import org.g19.lab04.payments.repositories.OutboxEventRepository
import org.g19.lab04.payments.paypal.PayPalService
import org.g19.lab04.payments.paypal.PayPalService.PayPalException
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class OrderServiceImpl(
    private val orderRepository: OrderRepository,
    private val outboxEventRepository: OutboxEventRepository,
    private val payPalService: PayPalService,
    private val objectMapper: ObjectMapper,
    private val reservationClient: ReservationServiceClient
) : OrderService {

    override fun createOrder(dto: CreateOrderDTO): CreateOrderResponseDTO {
        requireNotNull(dto.idempotencyKey) { "Idempotency-Key is required" }
        require(dto.idempotencyKey.isNotBlank()) { "Idempotency-Key cannot be blank" }
        require(dto.amount > BigDecimal.ZERO) { "Amount must be positive" }
        require(dto.currency.length == 3) { "Currency must be a valid 3-letter code" }

        if (!reservationClient.exists(dto.reservationId)) {
            throw ReservationNotFoundException("Reservation with id ${dto.reservationId} not found")
        }

        dto.idempotencyKey.let { key ->
            orderRepository.findByIdempotencyKey(key)?.let { existing ->
                return CreateOrderResponseDTO(
                    id = existing.id!!,
                    approvalLink = existing.paypalApprovalLink
                )
            }
        }

        val ppResult = try {
            payPalService.createOrder(dto)
        }catch (e: PayPalException) {
            throw PaymentProcessingException(e.message.toString(), e)
        }
        val newOrder = Order(
            state = OrderStateEnum.CREATED,
            reservationId = dto.reservationId,
            createdAt = Instant.now(),
            paypalOrderId = ppResult.paypalOrderId,
            paypalApprovalLink = ppResult.approvalLink,
            currency = dto.currency,
            amount = dto.amount.toDouble(),
            idempotencyKey = dto.idempotencyKey
        )
        val saved = orderRepository.save(newOrder)
        saveOutboxEvent(saved, "created")

        return CreateOrderResponseDTO(
            id = saved.id!!,
            approvalLink = saved.paypalApprovalLink
        )
    }

    override fun getAllOrders(): List<OrderResponseDTO> =
        orderRepository.findAll().map { OrderResponseDTO.fromEntity(it) }

    override fun getOrder(id: UUID): OrderResponseDTO {
        val order = orderRepository.findById(id)
            .orElseThrow { OrderNotFoundException("Order not found: $id") }
        return OrderResponseDTO.fromEntity(order)
    }

    override fun captureOrder(id: UUID, token: String, payerId: String): OrderResponseDTO {
        val order = orderRepository.findById(id)
            .orElseThrow { OrderNotFoundException(id.toString()) }

        return captureOrderByPaypalId(order.paypalOrderId!!, payerId)
    }


    override fun cancelOrder(id: UUID, token: String) {
        require(token.isNotBlank()) { "Token must not be blank" }

        val order = orderRepository.findById(id)
            .orElseThrow { OrderNotFoundException("Order not found: $id") }

        if (order.state !in listOf(OrderStateEnum.CREATED, OrderStateEnum.AUTHORIZED)) {
            throw IllegalStateException("Cannot cancel order in state ${order.state}")
        }

        order.state = OrderStateEnum.CANCELLED
        val updated = orderRepository.save(order)
        saveOutboxEvent(updated, "cancelled")
    }

    private fun saveOutboxEvent(order: Order, eventType: String) {
        val payload = objectMapper.writeValueAsString(
            mapOf(
                "orderId" to order.id,
                "reservationId" to order.reservationId,
                "paypalOrderId" to order.paypalOrderId,
                "state" to order.state.name,
                "amount" to order.amount,
                "currency" to order.currency
            )
        )
        val event = OutboxEvent(
            aggregateType = "Order",
            aggregateId = order.id!!,
            type = eventType,
            payload = payload,
            createdAt = Instant.now()
        )
        outboxEventRepository.save(event)
    }

    @Transactional
    override fun captureOrderByPaypalId(paypalOrderId: String, payerId: String): OrderResponseDTO {
        require(paypalOrderId.isNotBlank()) { "PayPal Order ID must not be blank" }
        require(payerId.isNotBlank()) { "PayerID must not be blank" }

        val order = orderRepository
            .findByPaypalOrderId(paypalOrderId)
            ?: throw OrderNotFoundException("Order with PayPal ID $paypalOrderId not found")

        if (order.state in listOf(OrderStateEnum.PAID, OrderStateEnum.VOIDED)) {
            return OrderResponseDTO.fromEntity(order)
        }

        val success = try {
            payPalService.captureOrder(paypalOrderId, payerId).success
        } catch (e: PayPalException) {
            false
        }

        val result = payPalService.captureOrder(paypalOrderId, payerId)
        order.state = if (result.success) OrderStateEnum.PAID else OrderStateEnum.VOIDED
        orderRepository.save(order)
        saveOutboxEvent(order, if (result.success) "paid" else "voided")

        return OrderResponseDTO.fromEntity(order)
    }

    @Transactional
    override fun voidOrderByPaypalId(paypalOrderId: String): OrderResponseDTO {
        require(paypalOrderId.isNotBlank()) { "PayPal Order ID must not be blank" }

        val order = orderRepository
            .findByPaypalOrderId(paypalOrderId)
            ?: throw OrderNotFoundException("Order with PayPal ID $paypalOrderId not found")

        if (order.state == OrderStateEnum.VOIDED) {
            return OrderResponseDTO.fromEntity(order)
        }

        if (order.state !in listOf(OrderStateEnum.CREATED, OrderStateEnum.AUTHORIZED)) {
            throw IllegalStateException("Cannot void order in state ${order.state}")
        }

        order.state = OrderStateEnum.VOIDED
        orderRepository.save(order)
        saveOutboxEvent(order, "voided")

        return OrderResponseDTO.fromEntity(order)
    }
}
