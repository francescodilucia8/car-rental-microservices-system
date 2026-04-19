package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.entities.VehicleEntity
import java.time.LocalDateTime
import java.util.UUID


interface AdditionalNoteService {

    fun getAdditionalNote(id: UUID): AdditionalNoteDTO

    fun getAdditionalNotes(
        note: String? = null,
        fromDate: LocalDateTime? = null,
        toDate: LocalDateTime? = null,
        vehicle: UUID? = null
    ): Collection<AdditionalNoteDTO>

    fun addAdditionalNote(additionalNote: AdditionalNoteDTO, vehicle: VehicleEntity): AdditionalNoteDTO

    fun updateAdditionalNote(id: UUID, additionalNote: AdditionalNoteDTO): AdditionalNoteDTO

}