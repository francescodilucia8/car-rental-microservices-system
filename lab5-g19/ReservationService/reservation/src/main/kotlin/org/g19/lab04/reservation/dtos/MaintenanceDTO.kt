package org.g19.lab04.reservation.dtos

import com.fasterxml.jackson.annotation.JsonProperty
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.jetbrains.annotations.NotNull
import java.util.*

data class MaintenanceDTO (
    @JsonProperty("description")
    @field:NotNull
    val description: String?= null,
    @JsonProperty("isDone")
    val isDone: Boolean?= null
): EntityBaseId<UUID>()