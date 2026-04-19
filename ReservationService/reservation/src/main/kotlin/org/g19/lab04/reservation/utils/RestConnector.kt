package org.g19.lab04.reservation.utils

import org.g19.lab04.reservation.models.User
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestClient
import org.springframework.web.client.toEntity
import org.springframework.web.util.UriComponentsBuilder

class RestConnector(
    private val restParams: RestParams
) {

    fun call(): ResponseEntity<User> {
        val uri = UriComponentsBuilder.fromHttpUrl(restParams.baseUrl)
        uri.path(restParams.path)
        uri.queryParams(restParams.queryParams)
        val client = RestClient
            .builder()
            .baseUrl(uri.buildAndExpand().toUriString())
            .build()
        val uriSpec = client.method(restParams.method)
        if(restParams.body != null) {
            uriSpec.body(restParams.body)
        }
        if(restParams.headers != null) {
            restParams.headers.forEach { (key, value) -> uriSpec.header(key, value) }
        }
        return uriSpec.retrieve()
            .toEntity()
    }

}