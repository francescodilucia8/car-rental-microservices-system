package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.ReservationStateDTO
import org.g19.lab04.reservation.entities.ReservationEntity

interface ReservationStateService {

    fun createState(
        dto: ReservationStateDTO,
        reservation: ReservationEntity
    ): ReservationStateDTO

}