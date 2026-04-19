package org.g19.lab04.reservation.exceptions

class ReservationNotFoundException(id: String) : RuntimeException("Reservation not found for id: $id")
