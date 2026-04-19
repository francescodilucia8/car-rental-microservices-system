package org.g19.lab04.payments.exceptions

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class ReservationNotFoundException(message: String) : RuntimeException(message)
