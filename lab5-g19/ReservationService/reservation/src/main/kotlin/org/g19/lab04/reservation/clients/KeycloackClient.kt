package org.g19.lab04.reservation.clients

import org.g19.lab04.reservation.config.KeycloakClientConfig
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpEntity
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED
import org.springframework.util.LinkedMultiValueMap

@Component
class KeycloackClient(
    @Autowired
    private val keycloakConfig: KeycloakClientConfig,
    private val restTemplate: RestTemplate
) {

    fun getAccessToken(): String{
        val headers = HttpHeaders().apply {
            contentType = APPLICATION_FORM_URLENCODED
        }
        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", keycloakConfig.clientId?: throw IllegalStateException("Client id missing"))
            add("client_secret", keycloakConfig.clientSecret?: throw IllegalStateException("Client secret missing"))
        }
        val request = HttpEntity(body, headers)
        val response = restTemplate.postForEntity(keycloakConfig.authServerUrl?: throw IllegalStateException("authServerUrl missing"), request, Map::class.java)
        return response.body?.get("access_token") as String

    }

}