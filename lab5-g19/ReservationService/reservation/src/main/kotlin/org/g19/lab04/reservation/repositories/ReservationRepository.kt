package org.g19.lab04.reservation.repositories

import jakarta.persistence.LockModeType
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.*

@Repository
interface ReservationRepository : JpaRepository<ReservationEntity, UUID>{

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM ReservationEntity r WHERE r.id = :id")
    fun findByIdForUpdate(id: UUID): Optional<ReservationEntity>

    @Query(
        """
            SELECT r 
                FROM ReservationEntity r
                WHERE (:userId IS NULL OR r.userId = :userId)
                AND (COALESCE(:reservationDateMin, r.reservationDate) <= r.reservationDate)
                AND (COALESCE(:reservationDateMax, r.reservationDate) >= r.reservationDate)
                AND (COALESCE(:expirationDateMin, r.expirationDate) <= r.expirationDate)
                AND (COALESCE(:expirationDateMax, r.expirationDate) >= r.expirationDate)
                AND (:minCost IS NULL OR r.cost BETWEEN :minCost AND :maxCost)
        """
    )
    fun findReservations(
        @Param("userId") userId: UUID? = null,
        @Param("reservationDateMin") reservationDateMin: LocalDateTime? = null,
        @Param("reservationDateMax") reservationDateMax: LocalDateTime? = null,
        @Param("expirationDateMin") expirationDateMin: LocalDateTime? = null,
        @Param("expirationDateMax") expirationDateMax: LocalDateTime? = null,
        @Param("minCost") minCost: Double? = null,
        @Param("maxCost") maxCost: Double? = null,
        pageable: Pageable
    ) : Page<ReservationEntity>

    @Query(
        """
            SELECT r.vehicle.id
            FROM ReservationEntity r 
            WHERE 
            r.expirationDate > :startDate
        """
    )
    fun findReservedVehicleIdsBetween(
        @Param("startDate") startDate: LocalDateTime
    ): List<UUID>

    @Query("""
    SELECT r FROM ReservationEntity r
    WHERE r.vehicle.id = :vehicleId
    AND r.reservationDate < :endDate
    AND r.expirationDate > :startDate
""")
    fun findReservationsByVehicleIdAndOverlap(
        @Param("vehicleId") vehicleId: UUID,
        @Param("startDate") startDate: LocalDateTime,
        @Param("endDate") endDate: LocalDateTime
    ): List<ReservationEntity>


}