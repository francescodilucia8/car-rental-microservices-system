package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.exceptions.*
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.http.ProblemDetail
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalControllerAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(CarModelNotFoundException::class)
    fun handleNotFound(ex: CarModelNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Model not found")
    }

    @ExceptionHandler(DuplicateCarModelException::class)
    fun handleDuplicate(ex: DuplicateCarModelException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Model already exists")
    }

    @ExceptionHandler(DuplicateVehicleConflictException::class)
    fun handleDuplicateVehicle(ex: DuplicateVehicleConflictException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Vehicle already exists")
    }

    @ExceptionHandler(InvalidModelDataException::class)
    fun handleInvalidModelData(ex: InvalidModelDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid model data")
    }

    @ExceptionHandler(InvalidVehicleDataException::class)
    fun handleInvalidVehicleData(ex: InvalidVehicleDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid vehicle data")
    }

    @ExceptionHandler(PricingNotFoundException::class)
    fun handleMissingPricing(ex: PricingNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.message ?: "Pricing entity could not be resolved")
    }

    @ExceptionHandler(VehicleNotFoundException::class)
    fun handleVehicleNotFound(ex: VehicleNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Vehicle not found")
    }

    @ExceptionHandler(CarModelForVehicleNotFoundException::class)
    fun handleCarModelForVehicleNotFound(ex: CarModelForVehicleNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Car model not found for vehicle")
    }

    @ExceptionHandler(MaintenanceNotFoundException::class)
    fun handleMaintenanceNotFound(ex: MaintenanceNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Maintenance record not found")
    }

    @ExceptionHandler(InvalidStatusTrackingDataException::class)
    fun handleInvalidStatusTrackingData(ex: InvalidStatusTrackingDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid status tracking data")
    }

    @ExceptionHandler(InvalidFeatureDataException::class)
    fun handleInvalidFeatureData(ex: InvalidFeatureDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid feature data")
    }

    @ExceptionHandler(InvalidTechSpecDataException::class)
    fun handleInvalidTechSpecData(ex: InvalidTechSpecDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid technical spec data")
    }

    @ExceptionHandler(TechSpecNotFoundException::class)
    fun handleTechSpecNotFound(ex: TechSpecNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Technical spec not found")
    }

    @ExceptionHandler(InvalidPricingDataException::class)
    fun handleInvalidPricingData(ex: InvalidPricingDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid pricing data")
    }

    @ExceptionHandler(InvalidAddNoteException::class)
    fun handleInvalidAddNote(ex: InvalidAddNoteException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid additional note data")
    }

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFound(ex: ReservationNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Reservation not found")
    }

    @ExceptionHandler(InvalidReservationException::class)
    fun handleInvalidReservation(ex: InvalidReservationException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid reservation data")
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.message ?: "Unexpected error")
    }
}
