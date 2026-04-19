package org.g19.lab04.usermanagement.dtos

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateStaffDTO(
    @JsonProperty("firstName")
    val firstName: String? = null,

    @JsonProperty("lastName")
    val lastName: String? = null,

    @JsonProperty("email")
    val email: String? = null,

    @JsonProperty("phoneNumber")
    val phoneNumber: String? = null,

    @JsonProperty("role")
    val role: String? = null
)
