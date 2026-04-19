package org.g19.lab04.usermanagement.exceptions

class FleetManagerNotFoundException(id: String) : RuntimeException("Fleet manager with id $id not found.")
