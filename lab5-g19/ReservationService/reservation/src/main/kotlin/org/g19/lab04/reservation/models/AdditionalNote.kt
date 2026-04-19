package org.g19.lab04.reservation.models

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidAddNoteException
import java.time.LocalDateTime
import java.util.*

data class AdditionalNote(
    var note: String ? = null,
    var date: LocalDateTime? = null,
    var vehicle: Vehicle? = null
): EntityBaseId<UUID>(){
    fun toDto(): AdditionalNoteDTO {
        return AdditionalNoteDTO(
            note = this.note?: throw InvalidAddNoteException("note should exist"),
            date = this.date,
            vehicle = this.vehicle?.id
        ).also { it.id = this.id }
    }
}
