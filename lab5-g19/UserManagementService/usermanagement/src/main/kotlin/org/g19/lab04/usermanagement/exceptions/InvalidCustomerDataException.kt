package org.g19.lab04.usermanagement.exceptions

class InvalidCustomerDataException(reason: String) : RuntimeException("Invalid customer data: $reason")