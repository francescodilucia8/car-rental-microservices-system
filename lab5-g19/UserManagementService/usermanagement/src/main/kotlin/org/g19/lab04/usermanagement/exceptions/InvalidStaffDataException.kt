package org.g19.lab04.usermanagement.exceptions

class InvalidStaffDataException(reason: String) : RuntimeException("Invalid staff data: $reason")