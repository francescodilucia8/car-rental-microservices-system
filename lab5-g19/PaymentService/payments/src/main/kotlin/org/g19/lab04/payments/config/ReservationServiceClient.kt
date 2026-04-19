package org.g19.lab04.payments.config

import org.g19.lab04.payments.clients.KeycloackClient
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.exchange
import java.util.UUID

@Component
class ReservationServiceClient(
    private val restTemplate: RestTemplate,
    private val keyclokClient: KeycloackClient,
    @Value("\${reservation.service.url}") private val baseUrl: String
) {
    fun exists(reservationId: UUID): Boolean {
        val url = "$baseUrl/api/v1/reservations/$reservationId"
        val accessToken = keyclokClient.getAccessToken()
        val headers = HttpHeaders().apply {
            setBearerAuth(accessToken)
        }
        val entity = HttpEntity<String>(headers)
        return try {
            restTemplate.exchange<Any>(
                url,
                HttpMethod.GET,
                entity
            )
            true
        } catch (e: HttpClientErrorException.NotFound) {
            false
        }
    }
}
