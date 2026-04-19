package org.g19.lab04.usermanagement.dtos

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateCustomerDTO(
    @JsonProperty("firstName")
    val firstName: String? = null,

    @JsonProperty("lastName")
    val lastName: String? = null,

    @JsonProperty("email")
    val email: String? = null,

    @JsonProperty("phoneNumber")
    val phoneNumber: String? = null,

    @JsonProperty("eligible")
    val eligible: Boolean? = null,

    @JsonProperty("preferences")
    val preferences: String? = null
)
