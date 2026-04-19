package org.g19.lab04.reservation.models.utils

enum class StatusTrackingEnum(
    value: String
) {
    AVAILABLE("available"),
    RENTED("rented"),
    UNDER_MAINTENANCE("under maintenance");

    companion object {
        fun fromValue(value: String) = valueOf(value.lowercase())

        fun allowedNextStates(status: StatusTrackingEnum): List<StatusTrackingEnum>{
            return when(status){
                AVAILABLE -> listOf(RENTED, UNDER_MAINTENANCE)
                RENTED -> listOf(AVAILABLE, UNDER_MAINTENANCE)
                UNDER_MAINTENANCE -> listOf(AVAILABLE, RENTED)
            }
        }

    }
}