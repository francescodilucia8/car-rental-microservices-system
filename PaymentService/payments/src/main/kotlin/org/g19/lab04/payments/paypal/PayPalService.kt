package org.g19.lab04.payments.paypal

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.AmountWithBreakdown
import com.paypal.sdk.models.CaptureOrderInput
import com.paypal.sdk.models.CheckoutPaymentIntent
import com.paypal.sdk.models.CreateOrderInput
import com.paypal.sdk.models.Order
import com.paypal.sdk.models.OrderApplicationContext
import com.paypal.sdk.models.OrderRequest
import com.paypal.sdk.models.PurchaseUnitRequest
import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class PayPalService(
    private val payPalClient: PaypalServerSdkClient,
    @Value("${'$'}{paypal.currency}") private val currency: String,
    @Value("${'$'}{paypal.return-url}") private val returnUrlTemplate: String,
    @Value("${'$'}{paypal.cancel-url}") private val cancelUrlTemplate: String
) {
    data class CreateOrderResult(
        val paypalOrderId: String,
        val approvalLink: String
    )
    data class CaptureResult(
        val success: Boolean
    )

    fun createOrder(dto: CreateOrderDTO): CreateOrderResult {
        try {
            val orderRequest = OrderRequest().apply {
                intent = CheckoutPaymentIntent.CAPTURE
                purchaseUnits = mutableListOf(
                    PurchaseUnitRequest().apply {
                        amount = AmountWithBreakdown().apply {
                            currencyCode = currency
                            value = dto.amount.toPlainString()
                        }
                    }
                )
                applicationContext = OrderApplicationContext().apply {
                    returnUrl = returnUrlTemplate
                    cancelUrl = cancelUrlTemplate
                }
            }
            val response = payPalClient.ordersController
                .createOrder(CreateOrderInput().apply { body = orderRequest })
            val ppOrder: Order = response.result

            val approvalLink = ppOrder.links.first { it.rel == "approve" }.href
            return CreateOrderResult(ppOrder.id, approvalLink)
        } catch (e: Exception) {
            throw PayPalException("Error during PayPal createOrder", e)
        }
    }

    fun captureOrder(paypalOrderId: String, payerId: String): CaptureResult {
        try {
            val input = CaptureOrderInput().apply { id = paypalOrderId }
            val resp = payPalClient.ordersController.captureOrder(input)
            return CaptureResult(resp.statusCode in 200..299)
        } catch (e: Exception) {
            throw PayPalException("Error during PayPal captureOrder", e)
        }
    }

    class PayPalException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
}
