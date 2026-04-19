package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import java.time.LocalDateTime
import java.util.UUID

data class AdditionalNoteDTO(
    @JsonProperty("note")
    var note: String,
    @JsonProperty("date")
    var date: LocalDateTime?,
    @JsonProperty("vehicle")
    var vehicle: UUID?
): EntityBaseId<UUID>()
