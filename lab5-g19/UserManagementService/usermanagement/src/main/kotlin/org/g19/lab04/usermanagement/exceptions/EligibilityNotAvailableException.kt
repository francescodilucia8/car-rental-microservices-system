package org.g19.lab04.usermanagement.exceptions

class EligibilityNotAvailableException(email: String) : RuntimeException("A customer with email $email already exists.")