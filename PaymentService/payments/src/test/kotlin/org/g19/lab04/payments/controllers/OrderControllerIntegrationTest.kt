package org.g19.lab04.payments.controllers
import com.fasterxml.jackson.databind.ObjectMapper
import org.g19.lab04.payments.IntegrationTest
import org.g19.lab04.payments.config.ReservationServiceClient
import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.entities.Order
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.paypal.PayPalService
import org.g19.lab04.payments.paypal.PayPalService.CaptureResult
import org.g19.lab04.payments.repositories.OrderRepository
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class OrderControllerIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var orderRepository: OrderRepository

    @MockitoBean
    private lateinit var payPalService: PayPalService

    @MockitoBean
    lateinit var reservationClient: ReservationServiceClient


    @BeforeEach
    fun cleanDb() {
        orderRepository.deleteAll()

    }

    @BeforeEach
    fun stubPayPal() {
        whenever(payPalService.createOrder(any())).thenAnswer {
            // generate a dummy approval link each call
            PayPalService.CreateOrderResult(
                paypalOrderId = UUID.randomUUID().toString(),
                approvalLink  = "http://stub.approval/${UUID.randomUUID()}"
            )
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `POST createOrder returns 201 and Location header`() {
        // given
        val idempotencyKey = UUID.randomUUID().toString()
        val requestDto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("123.45"),
            currency = "USD",
            idempotencyKey = null
        )
        val requestJson = objectMapper.writeValueAsString(requestDto)

        // when
        whenever(reservationClient.exists(any<UUID>()))
            .thenReturn(true)
        val mvcResult = mockMvc.perform(
            post("/api/v1/orders")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )

            .andExpect(status().isCreated)
            .andExpect(header().string("Location", startsWith("/api/v1/orders/")))
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.approvalLink").exists())
            .andReturn()


        // then
        val returnedId = objectMapper
            .readTree(mvcResult.response.contentAsString)
            .get("id").asText()
        assertTrue(orderRepository.existsById(UUID.fromString(returnedId)))
    }

    @Test
    @Transactional
    @Rollback
    fun `POST createOrder is idempotent`() {
        // given
        val idempotencyKey = UUID.randomUUID().toString()
        val requestDto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("50.00"),
            currency = "EUR",
            idempotencyKey = null
        )
        val requestJson = objectMapper.writeValueAsString(requestDto)

        // when
        whenever(reservationClient.exists(any<UUID>()))
            .thenReturn(true)
        val mvcResult1 = mockMvc.perform(
            post("/api/v1/orders")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )
            .andExpect(status().isCreated)
            .andReturn()

        val mvcResult2 = mockMvc.perform(
            post("/api/v1/orders")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )
            .andExpect(status().isCreated)
            .andReturn()

        whenever(reservationClient.exists(any<UUID>()))
            .thenReturn(true)

        // then
        val id1 = objectMapper
            .readTree(mvcResult1.response.contentAsString)
            .get("id").asText()
        val id2 = objectMapper
            .readTree(mvcResult2.response.contentAsString)
            .get("id").asText()
        assertEquals(id1, id2)
        assertEquals(1, orderRepository.count())
    }

    @Test
    fun `POST createOrder without Idempotency-Key header returns 400`() {
        // given
        val requestDto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("10.00"),
            currency = "USD",
            idempotencyKey = null
        )
        val requestJson = objectMapper.writeValueAsString(requestDto)

        // when / then
        mockMvc.perform(
            post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST createOrder with invalid amount returns 400`() {
        // given
        val idempotencyKey = UUID.randomUUID().toString()
        val requestDto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal.ZERO,
            currency = "USD",
            idempotencyKey = null
        )
        val requestJson = objectMapper.writeValueAsString(requestDto)

        // when / then
        mockMvc.perform(
            post("/api/v1/orders")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson)
        )
            .andExpect(status().isBadRequest)
    }
    @Test
    @Transactional
    @Rollback
    fun `GET getAllOrders returns empty list`() {
        mockMvc.get("/api/v1/orders") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$").isArray()
            jsonPath("$").isEmpty()
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `GET getAllOrders returns list of orders`() {
        // given
        val order1 = orderRepository.save(org.g19.lab04.payments.entities.Order(
            state = org.g19.lab04.payments.entities.utils.OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "pp1",
            paypalApprovalLink = "link1",
            currency = "USD",
            amount = 10.0,
            idempotencyKey = "key1"
        ))
        val order2 = orderRepository.save(org.g19.lab04.payments.entities.Order(
            state = org.g19.lab04.payments.entities.utils.OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "pp2",
            paypalApprovalLink = "link2",
            currency = "EUR",
            amount = 20.0,
            idempotencyKey = "key2"
        ))

        // when / then
        mockMvc.get("/api/v1/orders") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$").isArray()
            jsonPath("$[0].id").value(order1.id.toString())
            jsonPath("$[1].id").value(order2.id.toString())
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `GET getOrder by id returns order`() {
        // given
        val saved = orderRepository.save(org.g19.lab04.payments.entities.Order(
            state = org.g19.lab04.payments.entities.utils.OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            createdAt = Instant.now(),
            paypalOrderId = "ppId",
            paypalApprovalLink = "link",
            currency = "USD",
            amount = 30.0,
            idempotencyKey = "key"
        ))
        val id = saved.id!!

        // when / then
        mockMvc.get("/api/v1/orders/$id") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id").value(id.toString())
        }
    }

    @Test
    fun `GET getOrder with non-existent id returns 404`() {
        val nonExist = UUID.randomUUID()
        mockMvc.get("/api/v1/orders/$nonExist") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }


    @Test
    @Transactional
    @Rollback
    fun `GET captureOrder should return 200 and update to CAPTURED on success`() {
        // given
        val order = orderRepository.save(
            Order(
                state = OrderStateEnum.CREATED,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "pp-success",
                paypalApprovalLink = "link",
                currency = "USD",
                amount = 5.0,
                idempotencyKey = "key"
            )
        )
        val token = "tok123"
        val payer = "payerABC"
        whenever(payPalService.captureOrder(order.paypalOrderId!!, payer))
            .thenReturn(CaptureResult(success = true))

        // when / then
        mockMvc.get("/api/v1/orders/${order.id}/capture") {
            param("token", token)
            param("PayerID", payer)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.id").value(order.id.toString())
        }

        // verify state
        val updated = orderRepository.findById(order.id!!).get()
        assertEquals(OrderStateEnum.PAID, updated.state) // Not quite sure if it should actually be CAPTURED?
    }

    @Test
    @Transactional
    @Rollback
    fun `GET captureOrder should return 200 and update to VOIDED on failure`() {
        val order = orderRepository.save(
            Order(
                state = OrderStateEnum.AUTHORIZED,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "pp-fail",
                paypalApprovalLink = "link",
                currency = "EUR",
                amount = 15.0,
                idempotencyKey = "key"
            )
        )
        val token = "tok456"
        val payer = "payerXYZ"
        whenever(payPalService.captureOrder(order.paypalOrderId!!, payer))
            .thenReturn(CaptureResult(success = false))

        mockMvc.get("/api/v1/orders/${order.id}/capture") {
            param("token", token)
            param("PayerID", payer)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }

        val updated = orderRepository.findById(order.id!!).get()
        assertEquals(OrderStateEnum.VOIDED, updated.state)
    }

    @Test
    fun `GET captureOrder non-existent id returns 404`() {
        mockMvc.get("/api/v1/orders/${UUID.randomUUID()}/capture") {
            param("token", "t")
            param("PayerID", "p")
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `GET captureOrder missing params returns 400`() {
        val order = orderRepository.save(
            Order(
                state = OrderStateEnum.CREATED,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "pp-param",
                paypalApprovalLink = "link",
                currency = "USD",
                amount = 8.0,
                idempotencyKey = "key"
            )
        )
        mockMvc.get("/api/v1/orders/${order.id}/capture") {
            // omit token and PayerID
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }

        mockMvc.get("/api/v1/orders/${order.id}/capture") {
            param("token", "tok")
            // omit PayerID
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    @Transactional
    @Rollback
    fun `GET cancelOrder should return 204 and cancel order`() {
        val order = orderRepository.save(
            Order(
                state = OrderStateEnum.CREATED,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "pp-cancel",
                paypalApprovalLink = "link",
                currency = "USD",
                amount = 12.0,
                idempotencyKey = "key"
            )
        )
        val token = "tokC"

        mockMvc.get("/api/v1/orders/${order.id}/cancel") {
            param("token", token)
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNoContent() } }

        val updated = orderRepository.findById(order.id!!).get()
        assertEquals(OrderStateEnum.CANCELLED, updated.state)
    }

    @Test
    fun `GET cancelOrder non-existent id returns 404`() {
        mockMvc.get("/api/v1/orders/${UUID.randomUUID()}/cancel") {
            param("token", "tok")
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `GET cancelOrder missing token returns 400`() {
        val order = orderRepository.save(
            Order(
                state = OrderStateEnum.CREATED,
                reservationId = UUID.randomUUID(),
                createdAt = Instant.now(),
                paypalOrderId = "pp-cancel",
                paypalApprovalLink = "link",
                currency = "USD",
                amount = 12.0,
                idempotencyKey = "key"
            )
        )
        mockMvc.get("/api/v1/orders/${order.id}/cancel") {
            // no token
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }
    }
}