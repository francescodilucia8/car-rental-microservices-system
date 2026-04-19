package org.g19.lab04.usermanagement.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.usermanagement.entities.Role
import java.util.UUID

data class CreateUserDTO(
    @JsonProperty("id")
    val id: UUID? = null,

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

    @JsonProperty("role")
    val role: Role? = null
)
