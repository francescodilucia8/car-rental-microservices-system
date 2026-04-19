package org.g19.lab04.payments.services

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.g19.lab04.payments.dtos.ReservationStateDTO
import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.OutboxEvent
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.kafka.OrderListener
import org.g19.lab04.payments.models.utils.ReservationStateEnum.*
import org.g19.lab04.payments.repositories.OrderRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.kafka.support.Acknowledgment
import java.time.Instant
import java.util.*
import kotlin.test.assertEquals

class OrderListenerTest {

    private val repository: OrderRepository = mock()
    private val ack: Acknowledgment = mock()
    private lateinit var listener: OrderListener
    private val mapper: ObjectMapper = ObjectMapper()
        .registerModule(JavaTimeModule())                  // ← teach Jackson about Instant, LocalDateTime, etc.
        .registerKotlinModule()                           // ← if you need the Kotlin module
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS) // optional: serialize dates as ISO strings
        .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)

    @BeforeEach
    fun setUp() {
        listener = OrderListener(
            repository,
            mapper
        )
    }

    @Test
    fun `handlingEventFromStateTable should ack and do nothing for non-payment states`() {
        val reservationId = UUID.randomUUID()
        val dto = ReservationStateDTO(reservation = reservationId, state = CREATED)
        val json = mapper.writeValueAsString(dto)

        listener.handlingEventFromStateTable(json, ack)

        verify(ack).acknowledge()
        verify(repository, never()).findByReservationId(any())
    }

    @Test
    fun `handlingEventFromStateTable should throw when reservation id is null`() {
        val dto = ReservationStateDTO(reservation = null, state = PAID)
        val json = mapper.writeValueAsString(dto)

        val ex = assertThrows<IllegalStateException> {
            listener.handlingEventFromStateTable(json, ack)
        }
        assert(ex.message!!.contains("Reservation id is null in event"))
    }

    @Test
    fun `handlingEventFromStateTable should throw when no order found`() {
        val reservationId = UUID.randomUUID()
        val dto = ReservationStateDTO(reservation = reservationId, state = PAID)
        val json = mapper.writeValueAsString(dto)

        whenever(repository.findByReservationId(reservationId)).thenReturn(null)

        val ex = assertThrows<IllegalStateException> {
            listener.handlingEventFromStateTable(json, ack)
        }
        assert(ex.message!!.contains("No payment order found for reservation $reservationId"))
    }

    @Test
    fun `handlingEventFromStateTable should capture order on PAID state`() {
        val reservationId = UUID.randomUUID()
        val order = Order(
            state = OrderStateEnum.CREATED,
            reservationId = reservationId,
            createdAt = Instant.now(),
            paypalOrderId = "pp-id",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 10.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }
        val dto = ReservationStateDTO(reservation = reservationId, state = PAID)
        val json = mapper.writeValueAsString(dto)

        whenever(repository.findByReservationId(reservationId)).thenReturn(order)

        listener.handlingEventFromStateTable(json, ack)

        assert(order.state == OrderStateEnum.CAPTURED)
        verify(repository).save(order)
        verify(ack).acknowledge()
    }

    @Test
    fun `handlingEventFromStateTable should void order on PAYMENT_FAILED state`() {
        val reservationId = UUID.randomUUID()
        val order = Order(
            state = OrderStateEnum.CREATED,
            reservationId = reservationId,
            createdAt = Instant.now(),
            paypalOrderId = "pp-id",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 10.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }
        val dto = ReservationStateDTO(reservation = reservationId, state = PAYMENT_FAILED)
        val json = mapper.writeValueAsString(dto)

        whenever(repository.findByReservationId(reservationId)).thenReturn(order)

        listener.handlingEventFromStateTable(json, ack)

        assert(order.state == OrderStateEnum.VOIDED)
        verify(repository).save(order)
        verify(ack).acknowledge()
    }

    @Test
    fun `handlingEventFromOutbox should update order to COMPLETED when event is paid`() {
        // arrange: build a full OutboxEvent JSON
        val orderId = UUID.randomUUID()
        val now = Instant.now()
        val fullEvent = OutboxEvent(
            aggregateType = "Order",
            aggregateId   = orderId,
            type          = "paid",
            payload       = "{}",
            createdAt     = now
        )
        val outboxJson = mapper.writeValueAsString(fullEvent)

        // arrange: stub repository to return an existing Order for that ID
        val order = Order(
            state             = OrderStateEnum.CREATED,
            reservationId     = UUID.randomUUID(),
            createdAt         = Instant.now(),
            paypalOrderId     = "pp-id",
            paypalApprovalLink= "link",
            currency          = "USD",
            amount            = 10.0,
            idempotencyKey    = "key"
        ).apply { id = orderId }
        whenever(repository.findById(orderId)).thenReturn(Optional.of(order))

        // act: feed the JSON into the listener
        listener.handlingEventFromOutbox(outboxJson, ack)

        // assert: verify the state transition and that save() was called
        assertEquals(OrderStateEnum.COMPLETED, order.state)
        verify(repository).save(order)
    }


    @Test
    fun `handlingEventFromOutbox should throw when order not found for paid event`() {
        // arrange
        val orderId = UUID.randomUUID()
        val now = Instant.now()
        val fullEvent = OutboxEvent(
            aggregateType = "Order",
            aggregateId   = orderId,
            type          = "paid",
            payload       = "{}",
            createdAt     = now
        )
        val outboxJson = mapper.writeValueAsString(fullEvent)

        // stub an empty lookup
        whenever(repository.findById(orderId)).thenReturn(Optional.empty())

        // act + assert
        val ex = assertThrows<OrderNotFoundException> {
            listener.handlingEventFromOutbox(outboxJson, ack)
        }
        assertEquals("Order not found", ex.message)
    }

    @Test
    fun `handlingEventFromOutbox should ignore unknown event types`() {
        // arrange: build an "other" event
        val eventId = UUID.randomUUID()
        val now = Instant.now()
        val fullEvent = OutboxEvent(
            aggregateType = "Order",
            aggregateId   = eventId,
            type          = "other",
            payload       = "irrelevant",
            createdAt     = now
        )
        val outboxJson = mapper.writeValueAsString(fullEvent)

        // act
        listener.handlingEventFromOutbox(outboxJson, ack)

        // assert: repository.save is never called
        verify(repository, never()).save(any())
        // and ack is untouched
        verifyNoInteractions(ack)
    }


}
