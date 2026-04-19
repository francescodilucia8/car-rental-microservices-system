package org.g19.lab04.reservation.entities

import jakarta.persistence.*
import org.g19.lab04.reservation.entities.utils.EntityBaseId
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.TechnicalSpec
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import java.util.*

@Entity
data class TechnicalSpecEntity(
    @Enumerated(EnumType.STRING)
    var engineType: EngineTypeEnum?,
    @Enumerated(EnumType.STRING)
    var transmission: TransmissionEnum?,
    @Enumerated(EnumType.STRING)
    var driveTrain: DriveTrainEnum?,
    var motorDisplacement: Int?,
    @OneToMany(
        mappedBy = "technicalSpec",
        cascade = [CascadeType.ALL],
        fetch = FetchType.LAZY
    )
    var vehicles: MutableSet<VehicleEntity> = mutableSetOf()
): EntityBaseId<UUID>(){
    companion object{
        fun getTechnicalSpec(model: TechnicalSpec): TechnicalSpecEntity {
            return TechnicalSpecEntity(
                engineType = model.engineType,
                transmission = model.transmission,
                driveTrain = model.driveTrain,
                motorDisplacement = model.motorDisplacement
            )
        }
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}
