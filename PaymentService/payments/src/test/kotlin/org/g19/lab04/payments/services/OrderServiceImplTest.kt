package org.g19.lab04.payments.services

import com.fasterxml.jackson.databind.ObjectMapper
import org.g19.lab04.payments.config.ReservationServiceClient
import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.dtos.ReservationDTO
import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.OutboxEvent
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.exceptions.PaymentProcessingException
import org.g19.lab04.payments.models.utils.ReservationStateEnum
import org.g19.lab04.payments.paypal.PayPalService
import org.g19.lab04.payments.paypal.PayPalService.PayPalException
import org.g19.lab04.payments.repositories.OrderRepository
import org.g19.lab04.payments.repositories.OutboxEventRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentCaptor
import org.mockito.kotlin.*
import org.springframework.test.util.ReflectionTestUtils
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.util.*

class OrderServiceImplTest {

    private val orderRepository: OrderRepository = mock()
    private val outboxEventRepository: OutboxEventRepository = mock()
    private val payPalService: PayPalService = mock()
    private val objectMapper: ObjectMapper = mock()
    private lateinit var orderService: OrderServiceImpl
    private val reservationClient: ReservationServiceClient = mock()

    //val orderId = UUID.fromString("00000000-0000-0000-0000-000000000042")



    @BeforeEach
    fun setUp() {
        orderService = OrderServiceImpl(
            orderRepository, outboxEventRepository, payPalService, objectMapper,reservationClient
        )
        whenever(reservationClient.exists(any<UUID>()))
            .thenReturn(true)

    }



    @Test
    fun `createOrder should throw when idempotencyKey is null`() {
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ONE,
            currency = "USD",
            idempotencyKey = null
        )

        val exception = assertThrows<IllegalArgumentException> {
            orderService.createOrder(dto)
        }
        assertEquals("Idempotency-Key is required", exception.message)
    }

    @Test
    fun `createOrder should throw when idempotencyKey is blank`() {
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ONE,
            currency = "USD",
            idempotencyKey = ""
        )

        val exception = assertThrows<IllegalArgumentException> {
            orderService.createOrder(dto)
        }
        assertEquals("Idempotency-Key cannot be blank", exception.message)
    }

    @Test
    fun `createOrder should throw when amount is non-positive`() {
        val dtoZero = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ZERO,
            currency = "USD",
            idempotencyKey = "key"
        )
        assertThrows<IllegalArgumentException> { orderService.createOrder(dtoZero) }

        val dtoNegative = dtoZero.copy(amount = BigDecimal("-10"))
        assertThrows<IllegalArgumentException> { orderService.createOrder(dtoNegative) }
    }

    @Test
    fun `createOrder should throw when currency code is invalid`() {
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ONE,
            currency = "US",
            idempotencyKey = "key"
        )
        val exception = assertThrows<IllegalArgumentException> {
            orderService.createOrder(dto)
        }
        assertEquals("Currency must be a valid 3-letter code", exception.message)
    }


    @Test
    fun `createOrder should return existing order if idempotencyKey already exists`() {
        // given
        val key = UUID.randomUUID().toString()
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ONE,
            currency = "USD",
            idempotencyKey = key
        )
        val existingId = UUID.fromString("00000000-0000-0000-0000-000000000042")

        // use a real Order, set its id field directly
        val existingOrder = Order(
            state = OrderStateEnum.CREATED,
            reservationId = dto.reservationId,
            createdAt = Instant.now(),
            paypalOrderId = "whatever",
            paypalApprovalLink = "http://approval.link",
            currency = dto.currency,
            amount = dto.amount.toDouble(),
            idempotencyKey = key
        ).apply { id = existingId }

        whenever(orderRepository.findByIdempotencyKey(key)).thenReturn(existingOrder)

        // when
        val response = orderService.createOrder(dto)

        // then
        assertEquals(existingId, response.id)
        assertEquals("http://approval.link", response.approvalLink)

        verify(orderRepository).findByIdempotencyKey(key)
        verifyNoMoreInteractions(payPalService, orderRepository, outboxEventRepository)
    }

    @Test
    fun `createOrder should create a new order and save outbox event`() {
        // given
        val key = UUID.randomUUID().toString()
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ONE,
            currency = "USD",
            idempotencyKey = key
        )
        whenever(orderRepository.findByIdempotencyKey(key)).thenReturn(null)

        // stub PayPal → real result object, not a mock
        val ppResult = PayPalService.CreateOrderResult(
            paypalOrderId = "PAYPAL123",
            approvalLink  = "http://paypal.link"
        )
        whenever(payPalService.createOrder(dto)).thenReturn(ppResult)

        // when repo.save() is called, capture the argument and return a saved instance
        val savedId = UUID.fromString("00000000-0000-0000-0000-000000000001")
        whenever(orderRepository.save(any<Order>())).thenAnswer { invocation ->
            val toSave = invocation.getArgument<Order>(0)
            // simulate JPA assigning the ID
            toSave.id = savedId
            toSave
        }

        whenever(objectMapper.writeValueAsString(any())).thenReturn("{something}")

        // when
        val response = orderService.createOrder(dto)

        // then
        assertEquals(savedId, response.id)
        assertEquals("http://paypal.link", response.approvalLink)

        // Verify order saved with correct properties
        val orderCaptor = argumentCaptor<Order>()
        verify(orderRepository).save(orderCaptor.capture())
        val capturedOrder = orderCaptor.firstValue
        assertEquals(OrderStateEnum.CREATED, capturedOrder.state)
        assertEquals(dto.reservationId, capturedOrder.reservationId)
        assertTrue(Instant.now().minusSeconds(5).isBefore(capturedOrder.createdAt)) // createdAt is recent
        assertEquals(ppResult.paypalOrderId, capturedOrder.paypalOrderId)
        assertEquals(ppResult.approvalLink, capturedOrder.paypalApprovalLink)
        assertEquals(dto.currency, capturedOrder.currency)
        assertEquals(dto.amount.toDouble(), capturedOrder.amount)
        assertEquals(dto.idempotencyKey, capturedOrder.idempotencyKey)

        // Verify outbox event saved
        val eventCaptor = argumentCaptor<OutboxEvent>()
        verify(outboxEventRepository).save(eventCaptor.capture())
        val capturedEvent = eventCaptor.firstValue
        assertEquals("Order", capturedEvent.aggregateType)
        assertEquals(savedId, capturedEvent.aggregateId)
        assertEquals("created", capturedEvent.type)
        assertEquals("{something}", capturedEvent.payload)
    }

    @Test
    fun `createOrder should wrap PayPal exceptions`() {
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("50"),
            currency = "USD",
            idempotencyKey = "another-key"
        )

        whenever(orderRepository.findByIdempotencyKey(dto.idempotencyKey.toString())).thenReturn(null)
        whenever(payPalService.createOrder(dto)).thenThrow(PayPalException("failure"))

        val exception = assertThrows<PaymentProcessingException> {
            orderService.createOrder(dto)
        }
        assertEquals("failure", exception.message)
    }

    @Test
    fun `getAllOrders should return mapped list of OrderResponseDTO`() {
        // given
        val uuid1 = UUID.randomUUID()
        val uuid2 = UUID.randomUUID()
        val order1 = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "P1",
            paypalApprovalLink = "L1",
            currency = "USD",
            amount = 10.0,
            idempotencyKey = "key1"
        ).apply { id = uuid1 }
        val order2 = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "P2",
            paypalApprovalLink = "L2",
            currency = "EUR",
            amount = 20.0,
            idempotencyKey = "key2"
        ).apply { id = uuid2 }

        whenever(orderRepository.findAll()).thenReturn(listOf(order1, order2))

        // when
        val result = orderService.getAllOrders()

        // then
        assertEquals(2, result.size)
        assertEquals(uuid1, result[0].id)
        assertEquals(uuid2, result[1].id)
    }

    @Test
    fun `getOrder should return OrderResponseDTO when order exists`() {
        // given
        val uuid = UUID.randomUUID()
        val order = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "P",
            paypalApprovalLink = "L",
            currency = "USD",
            amount = 15.0,
            idempotencyKey = "key"
        ).apply { id = uuid }

        whenever(orderRepository.findById(uuid)).thenReturn(Optional.of(order))

        // when
        val result = orderService.getOrder(uuid)

        // then
        assertEquals(uuid, result.id)

    }

    @Test
    fun `getOrder should throw OrderNotFoundException when order does not exist`() {
        // given
        val uuid = UUID.randomUUID()
        whenever(orderRepository.findById(uuid)).thenReturn(Optional.empty())

        // when / then
        val exception = assertThrows<OrderNotFoundException> {
            orderService.getOrder(uuid)
        }
        assertEquals("Order not found: $uuid", exception.message)
    }

    @Test
    fun `captureOrder should invoke captureOrderByPaypalId and return its result`() {
        val uuid = UUID.randomUUID()
        val paypalId = "PAYPAL123"
        val token = "token"
        val payerId = "payerXYZ"
        val orderEntity = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = paypalId,
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 50.0,
            idempotencyKey = "key"
        ).apply { id = uuid }

        whenever(orderRepository.findById(uuid)).thenReturn(Optional.of(orderEntity))

        // spy on service to stub private delegation
        val spyService = spy(orderService)
        val expectedDto = OrderResponseDTO(
            id = uuid,
            state = orderEntity.state,
            reservationId = orderEntity.reservationId,
            paypalOrderId = paypalId,
            amount = BigDecimal.valueOf(orderEntity.amount),
            currency = orderEntity.currency,
            createdAt = Instant.now(),
            idempotencyKey = "key",
            approvalLink = "http://paypal.link"
        )
        doReturn(expectedDto).`when`(spyService).captureOrderByPaypalId(paypalId, payerId)

        val result = spyService.captureOrder(uuid, token, payerId)

        assertEquals(expectedDto, result)
        verify(spyService).captureOrderByPaypalId(paypalId, payerId)
    }

    @Test
    fun `captureOrder should throw OrderNotFoundException when order not found`() {
        val uuid = UUID.randomUUID()
        whenever(orderRepository.findById(uuid)).thenReturn(Optional.empty())

        val exception = assertThrows<OrderNotFoundException> {
            orderService.captureOrder(uuid, "token", "payer")
        }
        assertEquals(uuid.toString(), exception.message)
    }


    @Test
    fun `cancelOrder should throw IllegalArgumentException for blank token`() {
        val uuid = UUID.randomUUID()
        assertThrows<IllegalArgumentException> {
            orderService.cancelOrder(uuid, " ")
        }
    }

    @Test
    fun `cancelOrder should throw OrderNotFoundException when order not found`() {
        val uuid = UUID.randomUUID()
        whenever(orderRepository.findById(uuid)).thenReturn(Optional.empty())

        val exception = assertThrows<OrderNotFoundException> {
            orderService.cancelOrder(uuid, "token")
        }
        assertEquals("Order not found: $uuid", exception.message)
    }

    @Test
    fun `cancelOrder should throw IllegalStateException for non-cancellable state`() {
        val uuid = UUID.randomUUID()
        val orderEntity = Order(
            state = OrderStateEnum.COMPLETED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "P",
            paypalApprovalLink = "L",
            currency = "USD",
            amount = 30.0,
            idempotencyKey = "key"
        ).apply { id = uuid }
        whenever(orderRepository.findById(uuid)).thenReturn(Optional.of(orderEntity))

        val exception = assertThrows<IllegalStateException> {
            orderService.cancelOrder(uuid, "token")
        }
        assertEquals("Cannot cancel order in state ${orderEntity.state}", exception.message)
    }

    @Test
    fun `cancelOrder should set state to CANCELLED and save outbox event`() {
        val uuid = UUID.randomUUID()
        val orderEntity = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "P",
            paypalApprovalLink = "L",
            currency = "USD",
            amount = 30.0,
            idempotencyKey = "key"
        ).apply { id = uuid }

        whenever(orderRepository.findById(uuid)).thenReturn(Optional.of(orderEntity))


        val updatedOrder = Order(
            state = OrderStateEnum.CANCELLED,
            reservationId = orderEntity.reservationId,
            createdAt = orderEntity.createdAt,
            paypalOrderId = orderEntity.paypalOrderId!!,
            paypalApprovalLink = orderEntity.paypalApprovalLink!!,
            currency = orderEntity.currency,
            amount = orderEntity.amount,
            idempotencyKey = orderEntity.idempotencyKey
        ).apply { id = uuid }

        whenever(orderRepository.save(any<Order>())).thenReturn(updatedOrder)
        whenever(objectMapper.writeValueAsString(any())).thenReturn("{}")
        whenever(outboxEventRepository.save(any<OutboxEvent>())).thenReturn(mock())

        orderService.cancelOrder(uuid, "token")

        // verify that save() was called with a state==CANCELLED
        verify(orderRepository).save(argThat { state == OrderStateEnum.CANCELLED })
        verify(outboxEventRepository).save(argThat {
            aggregateType == "Order" &&
                    aggregateId == uuid &&
                    type == "cancelled" &&
                    payload.isNotBlank()
        })
    }

    @Test
    fun `saveOutboxEvent should serialize correct map and save OutboxEvent`() {
        // given
        val uuid = UUID.randomUUID()
        val order = Order(
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "PAYPAL123",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 100.0,
            idempotencyKey = "key"
        ).apply { id = uuid }
        val eventType = "test-event"

        // capture the map passed into writeValueAsString(...)
        val mapCaptor = argumentCaptor<Map<String, Any?>>()
        whenever(objectMapper.writeValueAsString(mapCaptor.capture()))
            .thenReturn("{\"ok\":true}")

        // capture the OutboxEvent passed into save(...)
        val eventCaptor = argumentCaptor<OutboxEvent>()
        whenever(outboxEventRepository.save(eventCaptor.capture()))
            .thenReturn(mock())

        // when: invoke the private method via reflection
        ReflectionTestUtils.invokeMethod<Void>(
            orderService,
            "saveOutboxEvent",
            order,
            eventType
        )

        // then: verify the map keys/values
        val capturedMap = mapCaptor.firstValue
        assertEquals(uuid,              capturedMap["orderId"])
        assertEquals(order.reservationId, capturedMap["reservationId"])
        assertEquals(order.paypalOrderId,  capturedMap["paypalOrderId"])
        assertEquals(order.state.name,     capturedMap["state"])
        assertEquals(order.amount,         capturedMap["amount"])
        assertEquals(order.currency,       capturedMap["currency"])

        // then: verify the OutboxEvent fields
        val savedEvent = eventCaptor.firstValue
        assertEquals("Order",       savedEvent.aggregateType)
        assertEquals(uuid,          savedEvent.aggregateId)
        assertEquals(eventType,     savedEvent.type)
        assertEquals("{\"ok\":true}", savedEvent.payload)
        assertNotNull(savedEvent.createdAt)
    }
    @Test
    fun `captureOrderByPaypalId should throw IllegalArgumentException for blank PayPal ID`() {
        val ex = assertThrows<IllegalArgumentException> {
            orderService.captureOrderByPaypalId("", "payer123")
        }
        assertEquals("PayPal Order ID must not be blank", ex.message)
    }

    @Test
    fun `captureOrderByPaypalId should throw IllegalArgumentException for blank PayerID`() {
        val ex = assertThrows<IllegalArgumentException> {
            orderService.captureOrderByPaypalId("PP123", "")
        }
        assertEquals("PayerID must not be blank", ex.message)
    }

    @Test
    fun `captureOrderByPaypalId should throw OrderNotFoundException when not found`() {
        val paypalId = "PP100"
        whenever(orderRepository.findByPaypalOrderId(paypalId)).thenReturn(null)

        val ex = assertThrows<OrderNotFoundException> {
            orderService.captureOrderByPaypalId(paypalId, "payerX")
        }
        assertEquals("Order with PayPal ID $paypalId not found", ex.message)
    }

    @Test
    fun `captureOrderByPaypalId should return DTO when state is PAID or VOIDED`() {
        listOf(OrderStateEnum.PAID, OrderStateEnum.VOIDED).forEach { state ->
            val order = Order(
                state = state,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "PP123",
                paypalApprovalLink = "link",
                currency = "USD",
                amount = 123.0,
                idempotencyKey = "key"
            ).apply { id = UUID.randomUUID() }

            whenever(orderRepository.findByPaypalOrderId(order.paypalOrderId!!))
                .thenReturn(order)

            val result = orderService.captureOrderByPaypalId(order.paypalOrderId!!, "payer123")
            assertEquals(order.id, result.id)
            verify(payPalService, never()).captureOrder(any(), any())
        }
    }

   /* @Test
    fun `captureOrderByPaypalId should set state to PAID and save event on successful capture`() {
        // given
        val paypalId = "PP200"
        val payerId  = "payer123"
        val orderId  = UUID.randomUUID()
        val order = Order(
            state             = OrderStateEnum.CREATED,
            reservationId     = UUID.randomUUID(),
            createdAt         = Instant.now(),
            paypalOrderId     = paypalId,
            paypalApprovalLink= "approvalLink",
            currency          = "EUR",
            amount            = 50.0,
            idempotencyKey    = "idem-key"
        ).apply { id = orderId }

        whenever(orderRepository.findByPaypalOrderId(paypalId))
            .thenReturn(order)

        // return a real success result
        val ppResult = CaptureOrderResult(success = true)
        whenever(payPalService.captureOrder(paypalId, payerId))
            .thenReturn(ppResult)

        // stub save and outbox
        whenever(orderRepository.save(any<Order>()))
            .thenAnswer { it.getArgument<Order>(0) }
        whenever(objectMapper.writeValueAsString(any()))
            .thenReturn("{}")
        whenever(outboxEventRepository.save(any<OutboxEvent>()))
            .thenReturn(mock())

        // when
        val dto = orderService.captureOrderByPaypalId(paypalId, payerId)

        // then
        assertEquals(orderId, dto.id)
        assertEquals(OrderStateEnum.PAID, order.state)
        verify(orderRepository).save(argThat { state == OrderStateEnum.PAID })
        verify(outboxEventRepository).save(argThat { type == "paid" })
    }*/

    /*@Test
    fun `captureOrderByPaypalId should set state to VOIDED and save event on failed capture`() {
        val order = Order(
            state = OrderStateEnum.AUTHORIZED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "PP201",
            paypalApprovalLink = "link",
            currency = "EUR",
            amount = 75.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }

        whenever(orderRepository.findByPaypalOrderId(order.paypalOrderId!!))
            .thenReturn(order)

        val ppResult = mock<PayPalService.CaptureOrderResult> {
            on { success } doReturn false
        }
        whenever(payPalService.captureOrder(order.paypalOrderId!!, "payerId"))
            .thenReturn(ppResult)

        whenever(orderRepository.save(any<Order>())).thenAnswer { it.getArgument<Order>(0) }
        whenever(objectMapper.writeValueAsString(any())).thenReturn("{}")
        whenever(outboxEventRepository.save(any<OutboxEvent>())).thenReturn(mock())

        val result = orderService.captureOrderByPaypalId(order.paypalOrderId!!, "payerId")

        assertEquals(order.id, result.id)
        assertEquals(OrderStateEnum.VOIDED, order.state)
        verify(orderRepository).save(argThat { state == OrderStateEnum.VOIDED })
        verify(outboxEventRepository).save(argThat { type == "voided" })
    }*/

    // ------------------ voidOrderByPaypalId tests ------------------
    @Test
    fun `voidOrderByPaypalId should throw IllegalArgumentException for blank PayPal ID`() {
        val ex = assertThrows<IllegalArgumentException> {
            orderService.voidOrderByPaypalId(" ")
        }
        assertEquals("PayPal Order ID must not be blank", ex.message)
    }

    @Test
    fun `voidOrderByPaypalId should throw OrderNotFoundException when not found`() {
        val paypalId = "PP300"
        whenever(orderRepository.findByPaypalOrderId(paypalId)).thenReturn(null)

        val ex = assertThrows<OrderNotFoundException> {
            orderService.voidOrderByPaypalId(paypalId)
        }
        assertEquals("Order with PayPal ID $paypalId not found", ex.message)
    }

    @Test
    fun `voidOrderByPaypalId should return DTO when already VOIDED`() {
        val order = Order(
            state = OrderStateEnum.VOIDED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "PP301",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 10.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }

        whenever(orderRepository.findByPaypalOrderId(order.paypalOrderId!!))
            .thenReturn(order)

        val result = orderService.voidOrderByPaypalId(order.paypalOrderId!!)
        assertEquals(order.id, result.id)
        verify(orderRepository, never()).save(any())
        verify(outboxEventRepository, never()).save(any())
    }

    @Test
    fun `voidOrderByPaypalId should throw IllegalStateException for non-cancellable state`() {
        val order = Order(
            state = OrderStateEnum.PAID,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "PP302",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 20.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }

        whenever(orderRepository.findByPaypalOrderId(order.paypalOrderId!!))
            .thenReturn(order)

        val ex = assertThrows<IllegalStateException> {
            orderService.voidOrderByPaypalId(order.paypalOrderId!!)
        }
        assertEquals("Cannot void order in state ${order.state}", ex.message)
    }

    @Test
    fun `voidOrderByPaypalId should set state to VOIDED and save event on success`() {
        val order = Order(
            state = OrderStateEnum.AUTHORIZED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "PP303",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 30.0,
            idempotencyKey = "key"
        ).apply { id = UUID.randomUUID() }

        whenever(orderRepository.findByPaypalOrderId(order.paypalOrderId!!))
            .thenReturn(order)

        whenever(orderRepository.save(any<Order>())).thenAnswer { it.getArgument<Order>(0) }
        whenever(objectMapper.writeValueAsString(any())).thenReturn("{}")
        whenever(outboxEventRepository.save(any<OutboxEvent>())).thenReturn(mock())

        val result = orderService.voidOrderByPaypalId(order.paypalOrderId!!)

        assertEquals(order.id, result.id)
        assertEquals(OrderStateEnum.VOIDED, order.state)
        verify(orderRepository).save(argThat { state == OrderStateEnum.VOIDED })
        verify(outboxEventRepository).save(argThat { type == "voided" })
    }
}
