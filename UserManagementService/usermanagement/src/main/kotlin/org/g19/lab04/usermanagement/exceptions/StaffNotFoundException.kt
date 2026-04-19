package org.g19.lab04.usermanagement.exceptions

class StaffNotFoundException(id: String) : RuntimeException("Staff member with id $id not found.")
