package org.g19.lab04.payments.exceptions

open class PaymentProcessingException(message: String, cause: Throwable? = null)
    : RuntimeException(message, cause)
