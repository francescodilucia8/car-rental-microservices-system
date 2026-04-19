package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.AdditionalNoteEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface AdditionalNoteRepository: JpaRepository<AdditionalNoteEntity, UUID> {

    @Query(
        "SELECT additional_note " +
                "FROM AdditionalNoteEntity additional_note " +
                "WHERE (:note IS NULL OR additional_note.note LIKE %:note%) " +
                "AND additional_note.date <= COALESCE(:fromDate, additional_note.date) " +
                "AND additional_note.date >= COALESCE(:toDate, additional_note.date) " +
                "AND (:vehicle IS NULL OR additional_note.vehicle.id = :vehicle )"
    )
    fun findAdditionalNoteByNoteOrDate(
        @Param("note") note: String? = null,
        @Param("fromDate") fromDate: LocalDateTime? = null,
        @Param("toDate") toDate: LocalDateTime? = null,
        @Param("vehicle") vehicle: UUID? = null
    ): Collection<AdditionalNoteEntity>

}