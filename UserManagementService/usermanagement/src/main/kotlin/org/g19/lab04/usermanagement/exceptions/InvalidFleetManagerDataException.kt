package org.g19.lab04.usermanagement.exceptions

class InvalidFleetManagerDataException(reason: String) : RuntimeException("Invalid fleet manager data: $reason")
