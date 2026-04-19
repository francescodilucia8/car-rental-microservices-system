package org.g19.lab04.usermanagement.exceptions

class UserNotFoundException(id: String) : RuntimeException("User with id $id not found.")
