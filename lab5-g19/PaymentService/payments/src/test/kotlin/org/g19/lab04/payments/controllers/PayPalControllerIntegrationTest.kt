package org.g19.lab04.payments.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.g19.lab04.payments.IntegrationTest
import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.entities.utils.OrderStateEnum
import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.services.OrderService
import org.hamcrest.Matchers.equalTo
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest

import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class PayPalControllerIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var orderService: OrderService

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    private lateinit var paypalId: String
    private lateinit var payerId: String
    private lateinit var responseDto: OrderResponseDTO

    @BeforeEach
    fun setUp() {
        paypalId = UUID.randomUUID().toString()
        payerId  = UUID.randomUUID().toString()
        responseDto = OrderResponseDTO(
            id = UUID.randomUUID(),
            state = OrderStateEnum.CREATED,
            reservationId = UUID.randomUUID(),
            paypalOrderId = paypalId,
            amount = BigDecimal("42.00"),
            currency = "USD",
            createdAt = Instant.now(),
            idempotencyKey = "key666",
            approvalLink = "http://paypal.link"
        )
        whenever(orderService.captureOrderByPaypalId(paypalId, payerId)).thenReturn(responseDto)
        whenever(orderService.voidOrderByPaypalId(paypalId)).thenReturn(responseDto)
    }

    @Test
    fun `GET return should delegate to captureOrderByPaypalId and return 200`() {
        mockMvc.get("/api/v1/paypal/return") {
            param("token", paypalId)
            param("PayerID", payerId)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId", equalTo(paypalId))
        }
    }

    @Test
    fun `GET return missing params returns 400`() {
        mockMvc.get("/api/v1/paypal/return") {
            // missing token and PayerID
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }

        mockMvc.get("/api/v1/paypal/return") {
            param("token", paypalId)
            // missing PayerID
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `GET return not found from service returns 404`() {
        val missingId = UUID.randomUUID().toString()
        whenever(orderService.captureOrderByPaypalId(missingId, payerId))
            .thenThrow(OrderNotFoundException("Order not found"))

        mockMvc.get("/api/v1/paypal/return") {
            param("token", missingId)
            param("PayerID", payerId)
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `GET cancel should delegate to voidOrderByPaypalId and return 200`() {
        mockMvc.get("/api/v1/paypal/cancel") {
            param("token", paypalId)
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.paypalOrderId", equalTo(paypalId))
        }
    }

    @Test
    fun `GET cancel missing token returns 400`() {
        mockMvc.get("/api/v1/paypal/cancel") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `GET cancel not found from service returns 404`() {
        val missingId = UUID.randomUUID().toString()
        whenever(orderService.voidOrderByPaypalId(missingId))
            .thenThrow(OrderNotFoundException("Order not found"))

        mockMvc.get("/api/v1/paypal/cancel") {
            param("token", missingId)
            accept = MediaType.APPLICATION_JSON
        }.andExpect { status { isNotFound() } }
    }
}
