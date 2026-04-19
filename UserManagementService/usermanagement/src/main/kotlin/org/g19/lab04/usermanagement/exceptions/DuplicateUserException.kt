package org.g19.lab04.usermanagement.exceptions

class DuplicateUserException(email: String) : RuntimeException("A user with email $email already exists.")