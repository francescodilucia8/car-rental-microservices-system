package org.g19.lab04.reservation.clients

import org.g19.lab04.reservation.config.KeycloakClientConfig
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.exchange
import java.util.*

data class CreatePaymentOrderRequest(
    val reservationId: UUID,
    val amount: Double,
    val currency: String
)

data class CreatePaymentOrderResponse(
    val id: UUID,
    val approvalLink: String
)

@Component
class PaymentClient(
    @Value("\${payment.service.url}") private val baseUrl: String,
    private val keycloakClient: KeycloackClient,
    private val restTemplate: RestTemplate
) {
    fun createOrder(reservationId: UUID, amount: Double, currency: String): CreatePaymentOrderResponse {
        val accessToken = keycloakClient.getAccessToken()
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_JSON
            set("Idempotency-Key", reservationId.toString())
            setBearerAuth(accessToken)
        }

        val body = CreatePaymentOrderRequest(reservationId, amount, currency)

        val response = restTemplate.postForEntity(
            "$baseUrl/api/v1/orders",
            HttpEntity(body, headers),
            CreatePaymentOrderResponse::class.java
        )

        return response.body ?: throw IllegalStateException("PaymentService response missing body")
    }

    fun captureOrder(orderId: UUID, token: String, payerId: String) {

        val accessToken = keycloakClient.getAccessToken()

        val headers = HttpHeaders().apply {
            setBearerAuth(accessToken)
        }

        val entity = HttpEntity<String>(headers)

        val url = "$baseUrl/api/v1/orders/$orderId/capture?token=$token&PayerID=$payerId"

        val response  = restTemplate
            .exchange(
                url,
                HttpMethod.GET,
                entity,
                String::class.java
            )

        if (!response.statusCode.is2xxSuccessful) {
            throw IllegalStateException("PaymentService capture failed: ${response.statusCode}")
        }
    }


}
