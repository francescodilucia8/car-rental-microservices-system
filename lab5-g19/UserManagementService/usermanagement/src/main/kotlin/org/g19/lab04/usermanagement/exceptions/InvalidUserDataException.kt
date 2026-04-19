package org.g19.lab04.usermanagement.exceptions

class InvalidUserDataException(reason: String) : RuntimeException("Invalid user data: $reason")