package org.g19.lab04.reservation.entities

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import jakarta.persistence.*
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import java.time.LocalDateTime
import java.util.UUID

@Entity
data class ReservationEntity(
    @Column(updatable = false)
    val userId: UUID ?= null,
    @Column(updatable = false)
    val reservationDate: LocalDateTime?= null,
    @Column
    var expirationDate: LocalDateTime? = null,
    @Column
    var cost: Double? = null,
    @ManyToOne(
        fetch = FetchType.LAZY
    )
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id")
    @JsonIgnoreProperties("reservations")
    val vehicle: VehicleEntity? = null ,
    @OneToMany(
        mappedBy = "reservation",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    val states: MutableSet<ReservationStateEntity> = mutableSetOf(),
) : EntityBaseId<UUID>() {

    fun toDTO(): ReservationDTO {
        return ReservationDTO(
            userId = userId,
            reservationDate = reservationDate,
            expirationDate = expirationDate,
            cost = cost,
            vehicle = vehicle?.let { it.id ?: throw Exception("vehicle id not found") },
        ).also {
            it.id = id
        }
    }
    override fun hashCode(): Int {
        return id.hashCode()
    }

}