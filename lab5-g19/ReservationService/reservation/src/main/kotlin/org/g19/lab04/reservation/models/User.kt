package org.g19.lab04.reservation.models

import java.util.UUID

data class User(
    val id: UUID?= null,
    val eligible: Boolean?= null
) {
}