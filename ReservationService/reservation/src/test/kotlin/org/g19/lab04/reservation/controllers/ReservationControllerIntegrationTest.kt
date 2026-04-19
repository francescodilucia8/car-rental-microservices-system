package org.g19.lab04.reservation.controllers

import com.fasterxml.jackson.databind.ObjectMapper
import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import org.g19.lab04.reservation.repositories.ReservationRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional
import org.springframework.test.annotation.Rollback
import java.time.LocalDateTime
import java.util.*
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ReservationControllerIntegrationTest : IntegrationTest() {


    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var reservationRepository: ReservationRepository

    @Autowired
    private lateinit var vehicleRepository: VehicleRepository

    @Test
    @Transactional
    @Rollback
    fun `should return 404 when getting non-existing reservation`() {
        val id = UUID.randomUUID()

        mockMvc.get("/api/v1/reservations/$id")
            .andExpect {
                status { isNotFound() }
            }
    }

    @Test
    @Transactional
    @Rollback
    fun `should delete reservation and return 204`() {
        val vehicle = vehicleRepository.save(
            VehicleEntity(
                licencePlate = "BB123BB",
                vehicleIdentificationNumber = "VIN000000001"
            )
        )

        val reservation = reservationRepository.save(
            ReservationEntity(
                userId = UUID.randomUUID(),
                reservationDate = LocalDateTime.now(),
                expirationDate = LocalDateTime.now().plusDays(2),
                cost = 50.0,
                vehicle = vehicle
            )
        )

        mockMvc.delete("/api/v1/reservations/${reservation.id}")
            .andExpect {
                status { isNoContent() }
            }

        assertFalse(reservationRepository.findById(reservation.id!!).isPresent)
    }

    @Test
    @Transactional
    @Rollback
    fun `should return 200 and reservation when exists`() {
        val vehicle = vehicleRepository.save(
            VehicleEntity(
                licencePlate = "CC456CC",
                vehicleIdentificationNumber = "VIN222222222"
            )
        )

        val reservation = reservationRepository.save(
            ReservationEntity(
                userId = UUID.randomUUID(),
                reservationDate = LocalDateTime.now(),
                expirationDate = LocalDateTime.now().plusDays(1),
                cost = 90.0,
                vehicle = vehicle
            )
        )

        mockMvc.get("/api/v1/reservations/${reservation.id}")
            .andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.id").value(reservation.id.toString())
                jsonPath("$.cost").value(90.0)
            }
    }

}
