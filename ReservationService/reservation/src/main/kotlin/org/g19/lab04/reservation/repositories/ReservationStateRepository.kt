package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.ReservationStateEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface ReservationStateRepository : JpaRepository<ReservationStateEntity, UUID>{

    fun findByReservation(reservation: ReservationEntity): Collection<ReservationStateEntity>

}