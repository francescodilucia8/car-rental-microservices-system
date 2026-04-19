package org.g19.lab04.usermanagement.exceptions

class DuplicateFleetManagerException(email: String) : RuntimeException("A fleet manager with email $email already exists.")