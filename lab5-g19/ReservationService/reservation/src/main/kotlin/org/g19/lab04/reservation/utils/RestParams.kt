package org.g19.lab04.reservation.utils

import org.springframework.http.HttpMethod
import org.springframework.util.MultiValueMap

data class RestParams(
    val baseUrl: String,
    val path: String = "",
    val method: HttpMethod,
    val body: Any? = null,
    val headers: Map<String, String>? = null,
    val queryParams: MultiValueMap<String, String>? = null
) {
}