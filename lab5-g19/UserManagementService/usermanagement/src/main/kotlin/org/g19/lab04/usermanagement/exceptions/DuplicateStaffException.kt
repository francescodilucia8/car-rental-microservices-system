package org.g19.lab04.usermanagement.exceptions

class DuplicateStaffException(email: String)  : RuntimeException("A staff member with email $email already exists.")