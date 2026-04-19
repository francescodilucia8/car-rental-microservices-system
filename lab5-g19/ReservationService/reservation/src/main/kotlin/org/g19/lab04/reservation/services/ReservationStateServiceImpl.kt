package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.ReservationStateDTO
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.ReservationStateEntity
import org.g19.lab04.reservation.repositories.ReservationStateRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class ReservationStateServiceImpl(
    @Autowired
    private val repository: ReservationStateRepository
): ReservationStateService {
    @Transactional
    override fun createState(dto: ReservationStateDTO, reservation: ReservationEntity): ReservationStateDTO {
        return repository.save(
            ReservationStateEntity(
                state = dto.state,
                date = LocalDateTime.now(),
                reservation = reservation
            )
        ).toDTO()
    }
}