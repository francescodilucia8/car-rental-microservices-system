package org.g19.lab04.reservation.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.*
import org.g19.lab04.reservation.dtos.ReservationStateDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import java.time.LocalDateTime
import java.util.UUID

@Entity
data class ReservationStateEntity (
    @Enumerated(EnumType.STRING)
    var state: ReservationStateEnum,
    var date: LocalDateTime,
    @ManyToOne(
        fetch = FetchType.LAZY,
    )
    @JsonIgnoreProperties("states")
    var reservation: ReservationEntity
): EntityBaseId<UUID>(){
    fun toDTO(): ReservationStateDTO{
        return ReservationStateDTO(
            state = state,
            reservation = reservation.id?: throw Exception("Reservation id is null")
        ).also{
            it.id = this.id?: throw Exception("ReservationState id is null")
        }
    }
}