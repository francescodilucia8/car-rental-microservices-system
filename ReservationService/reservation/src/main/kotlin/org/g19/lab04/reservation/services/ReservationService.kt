package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.clients.CreatePaymentOrderResponse
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.springframework.data.domain.Page
import java.util.UUID

interface ReservationService {

    fun createReservation(dto: ReservationDTO): ReservationDTO

    fun getReservations(
        userId: String? = null,
        reservationDateMin: String? = null,
        reservationDateMax: String? = null,
        expirationDateMin: String? = null,
        expirationDateMax: String? = null,
        minCost: Double? = null,
        maxCost: Double? = null,
        vehicle: String? = null,
        state: String? = null,
        pageSize: Int = 10,
        pageNumber: Int = 0
    ): Page<ReservationDTO>

    fun updateReservation(id: UUID, dto: ReservationDTO): ReservationDTO

    fun getReservation(id: UUID): ReservationDTO

    fun getAvailableVehicles(start: String, end: String): List<VehicleResponseDTO>

    fun pickupReservation(id: UUID)

    fun dropOffReservation(id: UUID)

    fun deleteReservation(id: UUID)

    fun generatePaymentOrder(id: UUID): CreatePaymentOrderResponse

    fun capturePayment(orderId: UUID, token: String, payerId: String)
}