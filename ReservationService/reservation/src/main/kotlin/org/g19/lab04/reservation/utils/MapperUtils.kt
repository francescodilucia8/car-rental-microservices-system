package org.g19.lab04.reservation.utils

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule

class
MapperUtils {
    companion object {
        val mapper = ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .registerModule(JavaTimeModule())

        fun<ENTITY, MODEL> toModel(value: ENTITY, type: Class<MODEL>): MODEL {
            return mapper.convertValue(value, type)
        }
    }
}