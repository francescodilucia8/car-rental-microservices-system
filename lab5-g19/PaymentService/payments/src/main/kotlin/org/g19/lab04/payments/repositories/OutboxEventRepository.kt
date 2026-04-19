package org.g19.lab04.payments.repositories

import org.g19.lab04.payments.entities.OutboxEvent
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OutboxEventRepository : JpaRepository<OutboxEvent, UUID>
