package org.g19.lab04.payments.kafka

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.dtos.ReservationStateDTO
import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.OutboxEvent
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.models.utils.ReservationStateEnum.*
import org.g19.lab04.payments.repositories.OrderRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

@Component
class OrderListener(
    @Autowired
    private val repository: OrderRepository,
    private val mapper: ObjectMapper
) {

    init {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }
    @KafkaListener(
        topics = ["reservation.public.reservation_state_entity"],
        groupId = "reservation"
    )
    fun handlingEventFromStateTable(
        value: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ){
        val reservationState = mapper.readValue(value, ReservationStateDTO::class.java)
        val reservationId: UUID = reservationState.reservation
            ?: throw IllegalStateException("Reservation id is null in event: $value")

        if (reservationState.state != PAID && reservationState.state != PAYMENT_FAILED) {
            ack.acknowledge()
            return
        }

        val order = repository.findByReservationId(reservationId)
            ?: throw IllegalStateException("No payment order found for reservation $reservationId")

        when (reservationState.state) {
            PAID -> order.state = OrderStateEnum.CAPTURED
            PAYMENT_FAILED -> order.state = OrderStateEnum.VOIDED
            else -> {
                ack.acknowledge()
                return
            }
        }

        repository.save(order)
        ack.acknowledge()
    }

    @KafkaListener(
        topics = ["orders.public.outbox_event"],
        groupId = "orders"
    )
    fun handlingEventFromOutbox(
        value: String,
        @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment
    ){
        val outboxEvent = mapper.readValue(value, OutboxEvent::class.java)
        val eventType = outboxEvent.type

        val event = mapper.readValue(value, OutboxEvent::class.java)
        val aggId = event.aggregateId

        if (aggId == null) {
            println("OutboxEvent without aggregateId: $value")
            ack.acknowledge()
            return
        }

        when (eventType) {
            "paid" -> { val order = repository.findById(outboxEvent.aggregateId).orElseThrow{throw OrderNotFoundException("Order not found")}
                        order.state = OrderStateEnum.COMPLETED
                        repository.save(order)
            }
            else -> println("Not managed outbox event type: $eventType")
        }

    }

}

