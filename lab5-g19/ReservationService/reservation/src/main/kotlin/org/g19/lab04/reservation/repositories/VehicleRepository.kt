package org.g19.lab04.reservation.repositories

import jakarta.persistence.LockModeType
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.UUID

@Repository
interface VehicleRepository : JpaRepository<VehicleEntity, UUID>{


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT v FROM VehicleEntity v WHERE v.id = :id")
    fun findByIdForUpdate(id: UUID): VehicleEntity?

    fun existsByLicencePlateOrVehicleIdentificationNumber(licencePlate: String?, vehicleIdentificationNumber: String?): Boolean

    @Query(
        """
        SELECT v 
        FROM VehicleEntity v 
        JOIN v.model m 
        JOIN v.technicalSpec ts 
        JOIN v.statusTracking st 
        JOIN v.additionalNotes an 
        WHERE (COALESCE(:model, m.model) = m.model) 
        AND (COALESCE(:manufacturer, m.manufacturer) = m.manufacturer) 
        AND (COALESCE(:engineTypeEnum, ts.engineType) = ts.engineType) 
        AND (COALESCE(:transmissionEnum, ts.transmission) = ts.transmission) 
        AND (COALESCE(:driveTrainEnum, ts.driveTrain) = ts.driveTrain) 
        AND (COALESCE(:motorDisplacementMin, ts.motorDisplacement) <= ts.motorDisplacement) 
        AND (COALESCE(:motorDisplacementMax, ts.motorDisplacement) >= ts.motorDisplacement) 
        AND (COALESCE(:status, st.status) = st.status) 
        AND (COALESCE(:kilometersTravelledMin, st.kilometersTravelled) <= st.kilometersTravelled) 
        AND (COALESCE(:kilometersTravelledMax, st.kilometersTravelled) >= st.kilometersTravelled) 
        AND (COALESCE(:statusDateMin, st.date) <= st.date) 
        AND (COALESCE(:statusDateMax, st.date) >= st.date) 
        AND (COALESCE(:note, an.note) LIKE an.note) 
        AND (COALESCE(:noteDateMin, an.date) <= an.date) 
        AND (COALESCE(:noteDateMax, an.date) >= an.date)
    """
    )
    fun findVehicles(
        @Param("model") model: String? = null,
        @Param("manufacturer") manufacturer: String? = null,
        @Param("engineTypeEnum") engineTypeEnum: EngineTypeEnum? = null,
        @Param("transmissionEnum") transmissionEnum: TransmissionEnum? = null,
        @Param("driveTrainEnum") driveTrainEnum: DriveTrainEnum? = null,
        @Param("motorDisplacementMin") motorDisplacementMin: Int? = null,
        @Param("motorDisplacementMax") motorDisplacementMax: Int? = null,
        @Param("status") status: StatusTrackingEnum? = null,
        @Param("kilometersTravelledMin") kilometersTravelledMin: Double? = null,
        @Param("kilometersTravelledMax") kilometersTravelledMax: Double? = null,
        @Param("statusDateMin") statusDateMin: LocalDateTime? = null,
        @Param("statusDateMax") statusDateMax: LocalDateTime? = null,
        @Param("note") note: String? = null,
        @Param("noteDateMin") noteDateMin: LocalDateTime? = null,
        @Param("noteDateMax") noteDateMax: LocalDateTime? = null,
    ): Collection<VehicleEntity>

    @Query(
        value = """
        SELECT v 
        FROM VehicleEntity v 
        JOIN v.model m 
        JOIN v.technicalSpec ts 
        JOIN v.statusTracking st 
        JOIN v.additionalNotes an 
        WHERE (COALESCE(:model, m.model) = m.model) 
        AND (COALESCE(:manufacturer, m.manufacturer) = m.manufacturer) 
        AND (COALESCE(:engineTypeEnum, ts.engineType) = ts.engineType) 
        AND (COALESCE(:transmissionEnum, ts.transmission) = ts.transmission) 
        AND (COALESCE(:driveTrainEnum, ts.driveTrain) = ts.driveTrain) 
        AND (COALESCE(:motorDisplacementMin, ts.motorDisplacement) <= ts.motorDisplacement) 
        AND (COALESCE(:motorDisplacementMax, ts.motorDisplacement) >= ts.motorDisplacement) 
        AND (COALESCE(:status, st.status) = st.status) 
        AND (COALESCE(:kilometersTravelledMin, st.kilometersTravelled) <= st.kilometersTravelled) 
        AND (COALESCE(:kilometersTravelledMax, st.kilometersTravelled) >= st.kilometersTravelled) 
        AND (COALESCE(:statusDateMin, st.date) <= st.date) 
        AND (COALESCE(:statusDateMax, st.date) >= st.date) 
        AND (COALESCE(:note, an.note) LIKE an.note) 
        AND (COALESCE(:noteDateMin, an.date) <= an.date) 
        AND (COALESCE(:noteDateMax, an.date) >= an.date)
    """,
        countQuery = """
        SELECT COUNT(v) 
        FROM VehicleEntity v 
        JOIN v.model m 
        JOIN v.technicalSpec ts 
        JOIN v.statusTracking st 
        JOIN v.additionalNotes an 
        WHERE (COALESCE(:model, m.model) = m.model) 
        AND (COALESCE(:manufacturer, m.manufacturer) = m.manufacturer) 
        AND (COALESCE(:engineTypeEnum, ts.engineType) = ts.engineType) 
        AND (COALESCE(:transmissionEnum, ts.transmission) = ts.transmission) 
        AND (COALESCE(:driveTrainEnum, ts.driveTrain) = ts.driveTrain) 
        AND (COALESCE(:motorDisplacementMin, ts.motorDisplacement) <= ts.motorDisplacement) 
        AND (COALESCE(:motorDisplacementMax, ts.motorDisplacement) >= ts.motorDisplacement) 
        AND (COALESCE(:status, st.status) = st.status) 
        AND (COALESCE(:kilometersTravelledMin, st.kilometersTravelled) <= st.kilometersTravelled) 
        AND (COALESCE(:kilometersTravelledMax, st.kilometersTravelled) >= st.kilometersTravelled) 
        AND (COALESCE(:statusDateMin, st.date) <= st.date) 
        AND (COALESCE(:statusDateMax, st.date) >= st.date) 
        AND (COALESCE(:note, an.note) LIKE an.note) 
        AND (COALESCE(:noteDateMin, an.date) <= an.date) 
        AND (COALESCE(:noteDateMax, an.date) >= an.date)
    """
    )
    fun findVehicles(
        @Param("model") model: String? = null,
        @Param("manufacturer") manufacturer: String? = null,
        @Param("engineTypeEnum") engineTypeEnum: EngineTypeEnum? = null,
        @Param("transmissionEnum") transmissionEnum: TransmissionEnum? = null,
        @Param("driveTrainEnum") driveTrainEnum: DriveTrainEnum? = null,
        @Param("motorDisplacementMin") motorDisplacementMin: Int? = null,
        @Param("motorDisplacementMax") motorDisplacementMax: Int? = null,
        @Param("status") status: StatusTrackingEnum? = null,
        @Param("kilometersTravelledMin") kilometersTravelledMin: Double? = null,
        @Param("kilometersTravelledMax") kilometersTravelledMax: Double? = null,
        @Param("statusDateMin") statusDateMin: LocalDateTime? = null,
        @Param("statusDateMax") statusDateMax: LocalDateTime? = null,
        @Param("note") note: String? = null,
        @Param("noteDateMin") noteDateMin: LocalDateTime? = null,
        @Param("noteDateMax") noteDateMax: LocalDateTime? = null,
        pageable: Pageable
    ): Page<VehicleEntity>


}