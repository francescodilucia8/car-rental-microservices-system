package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidAddNoteException
import org.g19.lab04.reservation.models.AdditionalNote
import java.time.LocalDateTime
import java.util.*

@Entity
data class AdditionalNoteEntity(
    var note: String,
    var date: LocalDateTime,
    @ManyToOne(
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    @JoinColumn( name = "vehicle_id", referencedColumnName = "id" )
    var vehicle: VehicleEntity?= null
): EntityBaseId<UUID>(){
    companion object{
        fun getAdditionalNote(model: AdditionalNote, vehicle: VehicleEntity?): AdditionalNoteEntity {
            return  AdditionalNoteEntity(
                note = model.note?: throw InvalidAddNoteException("Missing additional note"),
                date = model.date?: LocalDateTime.now()
            ).also { it.vehicle = vehicle }
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

}
