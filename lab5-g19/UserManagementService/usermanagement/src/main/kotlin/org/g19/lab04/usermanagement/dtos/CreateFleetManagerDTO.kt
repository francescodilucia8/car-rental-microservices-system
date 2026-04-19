package org.g19.lab04.usermanagement.dtos

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateFleetManagerDTO(
    @JsonProperty("firstName")
    val firstName: String? = null,

    @JsonProperty("lastName")
    val lastName: String? = null,

    @JsonProperty("email")
    val email: String? = null,

    @JsonProperty("phoneNumber")
    val phoneNumber: String? = null,

    @JsonProperty("areaOfResponsibility")
    val areaOfResponsibility: String? = null
)
