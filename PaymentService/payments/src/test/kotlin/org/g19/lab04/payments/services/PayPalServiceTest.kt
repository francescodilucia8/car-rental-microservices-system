package org.g19.lab04.payments.services

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.CaptureOrderInput
import com.paypal.sdk.models.CreateOrderInput
import com.paypal.sdk.models.LinkDescription
import com.paypal.sdk.models.LinkHttpMethod
import com.paypal.sdk.models.Order
import com.paypal.sdk.models.CheckoutPaymentIntent
import com.paypal.sdk.models.OrderApplicationContext
import com.paypal.sdk.models.PurchaseUnitRequest
import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.paypal.PayPalService
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Answers.RETURNS_DEEP_STUBS
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigDecimal
import java.util.*

class PayPalServiceTest {
    private val payPalClient: PaypalServerSdkClient = mock(defaultAnswer = RETURNS_DEEP_STUBS)
    private val currency = "USD"
    private val returnUrl = "https://return.url"
    private val cancelUrl = "https://cancel.url"
    private lateinit var service: PayPalService

    @BeforeEach
    fun setUp() {
        service = PayPalService(payPalClient, currency, returnUrl, cancelUrl)
    }

    @Test
    fun `createOrder should return CreateOrderResult on success`() {
        // given
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("99.99"),
            currency = "EUR",
            idempotencyKey = "key123"
        )
        val linkApproval = LinkDescription().apply {
            href = "http://approve"
            rel = "approve"
            method = LinkHttpMethod.GET
        }
        val ppOrder = Order().apply {
            id = "order123"
            links = listOf(linkApproval)
        }
        whenever(payPalClient.ordersController.createOrder(any<CreateOrderInput>()).result)
            .thenReturn(ppOrder)

        // when
        val result = service.createOrder(dto)

        // then
        assertEquals("order123", result.paypalOrderId)
        assertEquals("http://approve", result.approvalLink)
        verify(payPalClient.ordersController).createOrder(any<CreateOrderInput>())
    }

    @Test
    fun `createOrder should wrap exception in PayPalException`() {
        // given
        val dto = CreateOrderDTO(
            reservationId = UUID.randomUUID(),
            amount = BigDecimal("50.00"),
            currency = "EUR",
            idempotencyKey = "key456"
        )
        whenever(payPalClient.ordersController.createOrder(any<CreateOrderInput>()))
            .thenThrow(RuntimeException("create error"))

        // when / then
        val ex = assertThrows<PayPalService.PayPalException> { service.createOrder(dto) }
        assertTrue(ex.message!!.contains("Error during PayPal createOrder"))
        assertTrue(ex.cause is RuntimeException)
    }

    @Test
    fun `captureOrder should return success true for 2xx status`() {
        // given
        whenever(payPalClient.ordersController.captureOrder(any<CaptureOrderInput>()).statusCode)
            .thenReturn(201)

        // when
        val result = service.captureOrder("order123", "payerXYZ")

        // then
        assertTrue(result.success)
        verify(payPalClient.ordersController).captureOrder(any<CaptureOrderInput>())
    }

    @Test
    fun `captureOrder should return success false for non-2xx status`() {
        // given
        whenever(payPalClient.ordersController.captureOrder(any<CaptureOrderInput>()).statusCode)
            .thenReturn(404)

        // when
        val result = service.captureOrder("order123", "payerXYZ")

        // then
        assertFalse(result.success)
        verify(payPalClient.ordersController).captureOrder(any<CaptureOrderInput>())
    }

    @Test
    fun `captureOrder should wrap exception in PayPalException`() {
        // given
        whenever(payPalClient.ordersController.captureOrder(any<CaptureOrderInput>()))
            .thenThrow(RuntimeException("capture error"))

        // when / then
        val ex = assertThrows<PayPalService.PayPalException> {
            service.captureOrder("order123", "payerXYZ")
        }
        assertTrue(ex.message!!.contains("Error during PayPal captureOrder"))
        assertTrue(ex.cause is RuntimeException)
    }
}



