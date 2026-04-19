package org.g19.lab04.usermanagement.exceptions

class CustomerNotFoundException(id: String) : RuntimeException("Customer with id $id not found.")
