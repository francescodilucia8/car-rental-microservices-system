package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.clients.CreatePaymentOrderResponse
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.dtos.VehicleResponseDTO
import org.g19.lab04.reservation.services.ReservationService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.*
import org.springframework.web.bind.annotation.*
import org.springframework.security.access.prepost.PreAuthorize
import java.util.UUID

@RestController
@RequestMapping("/api/v1/reservations")
class ReservationController(
    @Autowired
    private val service: ReservationService
) {

    @PostMapping(
        value = [""]
    )
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun reservations(
        @RequestBody dto: ReservationDTO
    ): ResponseEntity<ReservationDTO> {
        return ok(service.createReservation(dto))
    }

    @GetMapping(
        value = [""]
    )
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun reservations(
        @RequestParam userId: String?,
        @RequestParam reservationDateMin: String?,
        @RequestParam reservationDateMax: String?,
        @RequestParam expirationDateMin: String?,
        @RequestParam expirationDateMax: String?,
        @RequestParam minCost: Double?,
        @RequestParam maxCost: Double?,
        @RequestParam vehicle: String?,
        @RequestParam state: String?
    ): ResponseEntity<Page<ReservationDTO>> {
        return ok(
            service.getReservations(
                userId = userId,
                reservationDateMin = reservationDateMin,
                reservationDateMax = reservationDateMax,
                expirationDateMin = expirationDateMin,
                expirationDateMax = expirationDateMax,
                minCost = minCost,
                maxCost = maxCost,
                vehicle = vehicle,
                state = state
            )
        )
    }

    @PutMapping(
        value = ["/{id}"]
    )
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun updateReservation(
        @PathVariable id: UUID,
        @RequestBody dto: ReservationDTO
    ): ResponseEntity<ReservationDTO> {
        return ok(service.updateReservation(id, dto))
    }

    @GetMapping(
        value = ["/{id}"]
    )
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun getReservation(
        @PathVariable id: UUID
    ): ResponseEntity<ReservationDTO> {
        return ok(service.getReservation(id))
    }

    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun checkAvailability(
        @RequestParam start: String,
        @RequestParam end: String
    ): ResponseEntity<List<VehicleResponseDTO>> {
        return ResponseEntity.ok(service.getAvailableVehicles(start, end))
    }

    @PutMapping("/{id}/pickup")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun pickupReservation(@PathVariable id: UUID): ResponseEntity<Void> {
        service.pickupReservation(id)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{id}/dropoff")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun dropOffReservation(@PathVariable id: UUID): ResponseEntity<Void> {
        service.dropOffReservation(id)
        return ResponseEntity.noContent().build()
    }


    @GetMapping("/{id}/payment-order")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun generatePaymentOrder(@PathVariable id: UUID): ResponseEntity<CreatePaymentOrderResponse> {
        return ResponseEntity.ok(service.generatePaymentOrder(id))
    }



    @PutMapping("/orders/{id}/capture")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun capturePayment(
        @PathVariable id: UUID,
        @RequestParam token: String,
        @RequestParam payerId: String
    ): ResponseEntity<Void> {
        service.capturePayment(id, token, payerId)
        return ResponseEntity.noContent().build()
    }



    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','STAFF','MANAGER')")
    fun deleteReservation(@PathVariable id: UUID): ResponseEntity<Void> {
        service.deleteReservation(id)
        return ResponseEntity.noContent().build()
    }

}