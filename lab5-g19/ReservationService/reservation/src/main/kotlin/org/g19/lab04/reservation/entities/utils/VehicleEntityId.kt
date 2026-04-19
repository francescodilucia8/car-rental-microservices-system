package org.g19.lab04.reservation.entities.utils

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class VehicleEntityId (
    @Column(name = "licence_plate")
    val licencePlate: String,
    @Column(name = "vehicle_identification_number")
    val vehicleIdentificationNumber: String
)