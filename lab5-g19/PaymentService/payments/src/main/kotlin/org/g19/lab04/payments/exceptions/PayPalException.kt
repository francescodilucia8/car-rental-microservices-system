package org.g19.lab04.payments.exceptions

class PayPalException(
    message: String,
    cause: Throwable? = null
) : PaymentProcessingException(message, cause)