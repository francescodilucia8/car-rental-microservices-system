package org.g19.lab04.usermanagement.controllers

import org.g19.lab04.usermanagement.exceptions.*
import org.springframework.http.HttpStatus.*
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalControllerAdvice : ResponseEntityExceptionHandler() {

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(ex: UserNotFoundException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(NOT_FOUND, ex.message ?: "User not found.")
    }

    @ExceptionHandler(DuplicateUserException::class)
    fun handleDuplicateUser(ex: DuplicateUserException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(CONFLICT, ex.message ?: "User already exists.")
    }

    @ExceptionHandler(InvalidUserDataException::class)
    fun handleInvalidUserData(ex: InvalidUserDataException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.message ?: "Invalid user data.")
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.message ?: "Invalid argument.")
    }

    @ExceptionHandler(EligibilityNotAvailableException::class)
    fun handleEligibilityNotAvailable(ex: EligibilityNotAvailableException): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(BAD_REQUEST, ex.message ?: "Eligibility not available for this user.")
    }

    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(INTERNAL_SERVER_ERROR, ex.message ?: "Unexpected error occurred.")
    }
}
