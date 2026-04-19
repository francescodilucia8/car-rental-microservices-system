package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.ReservationStateDTO
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.ReservationStateEntity
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import org.g19.lab04.reservation.repositories.ReservationStateRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import java.time.LocalDateTime
import java.util.*

@ExtendWith(MockitoExtension::class)
class ReservationStateServiceImplTest {

    @Mock
    lateinit var repository: ReservationStateRepository

    @InjectMocks
    lateinit var reservationStateService: ReservationStateServiceImpl

    @Test
    fun `createState should save and return ReservationStateDTO`() {
        val reservation = ReservationEntity().apply {
            id = UUID.randomUUID()
        }

        val dto = ReservationStateDTO(
            state = ReservationStateEnum.CREATED,
            reservation = reservation.id
        )

        val savedEntity = ReservationStateEntity(
            state = ReservationStateEnum.CREATED,
            date = LocalDateTime.now(),
            reservation = reservation
        ).apply { id = UUID.randomUUID() }

        whenever(repository.save(any<ReservationStateEntity>())).thenReturn(savedEntity)

        val result = reservationStateService.createState(dto, reservation)

        assertNotNull(result.id)
        assertEquals(ReservationStateEnum.CREATED, result.state)
        assertEquals(reservation.id, result.reservation)
    }
}