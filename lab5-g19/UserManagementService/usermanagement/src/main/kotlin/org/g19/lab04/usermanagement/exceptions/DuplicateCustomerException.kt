package org.g19.lab04.usermanagement.exceptions

class DuplicateCustomerException(email: String) : RuntimeException("A customer with email $email already exists.")