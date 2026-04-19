package org.g19.lab04.reservation.dtos.utils

import com.fasterxml.jackson.annotation.JsonProperty


data class ModelIdDTO(
    @JsonProperty("model")
    val model: String,
    @JsonProperty("manufacturer")
    val manufacturer: String
)