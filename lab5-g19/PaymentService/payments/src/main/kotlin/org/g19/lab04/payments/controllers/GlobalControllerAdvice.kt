package org.g19.lab04.payments.controllers

import org.g19.lab04.payments.exceptions.OrderNotFoundException
import org.g19.lab04.payments.exceptions.PaymentProcessingException
import org.g19.lab04.payments.exceptions.ReservationNotFoundException
import org.springframework.http.HttpStatus.*
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalControllerAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(OrderNotFoundException::class)
    fun handleOrderNotFound(ex: OrderNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(NOT_FOUND, ex.message ?: "Order not found.")
    }

    @ExceptionHandler(PaymentProcessingException::class)
    fun handlePaymentError(ex: PaymentProcessingException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(INTERNAL_SERVER_ERROR, ex.message ?: "Payment processing failed.")
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.message ?: "Invalid argument.")
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(INTERNAL_SERVER_ERROR, ex.message ?: "Unexpected error occurred.")
    }
}
