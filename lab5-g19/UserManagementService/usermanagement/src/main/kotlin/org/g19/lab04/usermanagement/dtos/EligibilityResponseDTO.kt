package org.g19.lab04.usermanagement.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import java.util.*

data class EligibilityResponseDTO(
    @JsonProperty("isEligible")
    val isEligible: Boolean? = null,

    @JsonProperty("customerId")
    val customerId: UUID? = null
)
