package org.g19.lab04.payments.entities

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import org.g19.lab04.payments.entities.utils.EntityBaseId
import java.time.Instant
import java.util.UUID

@Entity
data class OutboxEvent(
    @JsonProperty("aggregate_id")
    val aggregateId: UUID,
    @JsonProperty("aggregate_type")
    val aggregateType: String?,
    val type: String,
    val payload: String,
    val createdAt: Instant = Instant.now(),
    val processed: Boolean = false
) : EntityBaseId<UUID>()