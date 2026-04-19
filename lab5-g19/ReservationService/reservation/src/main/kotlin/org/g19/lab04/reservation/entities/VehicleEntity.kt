package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.FeatureEntity
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import org.g19.lab04.reservation.models.Vehicle
import java.util.UUID

@Entity
@Table(
    name = "vehicle",
    uniqueConstraints = [UniqueConstraint(columnNames = ["licence_plate", "vehicle_identification_number"])]
)
data class VehicleEntity(
    @Column(name = "licence_plate")
    val licencePlate: String,
    @Column(name = "vehicle_identification_number")
    val vehicleIdentificationNumber: String,
    @OneToMany(
        mappedBy = "vehicle",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var statusTracking: MutableSet<StatusTrackingEntity> = mutableSetOf(),
    @OneToMany(
        mappedBy = "vehicle",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var additionalNotes: MutableSet<AdditionalNoteEntity> = mutableSetOf(),
    @OneToMany(
        mappedBy = "vehicle",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var features: MutableSet<FeatureEntity> = mutableSetOf(),
    @ManyToOne(
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    @JoinColumn(name = "technical_spec_id", referencedColumnName = "id")
    var technicalSpec: TechnicalSpecEntity? = null,
    @ManyToOne(
        fetch = FetchType.LAZY
    )
    @JoinColumn(name = "model_id", referencedColumnName = "id")
    var model: ModelEntity? = null,
    @OneToMany(
        mappedBy = "vehicle",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var reservations: MutableList<ReservationEntity> = mutableListOf()
) : EntityBaseId<UUID>() {
    companion object {
        fun getVehicle(
            vehicle: Vehicle
        ): VehicleEntity {
            return VehicleEntity(
                licencePlate = vehicle.licencePlate ?: throw InvalidModelDataException("licencePlate is mandatory"),
                vehicleIdentificationNumber = vehicle.vehicleIdentificationNumber ?: throw InvalidModelDataException("vehicleIdentificationNumber is mandatory")
            )
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }

}
