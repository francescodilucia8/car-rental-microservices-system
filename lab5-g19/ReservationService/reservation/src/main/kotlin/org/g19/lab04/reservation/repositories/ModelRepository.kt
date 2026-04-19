package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

@Repository
interface ModelRepository: JpaRepository<ModelEntity, UUID> {

    fun existsByManufacturerAndModel(manufacturer: String, model: String): Boolean

    @Query(
        """
        SELECT m 
        FROM ModelEntity m 
        WHERE (:modelYear IS NULL OR m.modelYear = :modelYear)
        AND (:fromYear IS NULL OR m.modelYear >= :fromYear)
        AND (:toYear IS NULL OR m.modelYear <= :toYear)
        AND (:segment IS NULL OR m.segment = :segment)
        AND (:numberOfDoors IS NULL OR m.numberOfDoors = :numberOfDoors)
        AND (:seatingCapacity IS NULL OR m.seatingCapacity = :seatingCapacity)
        AND (:luggageCapacity IS NULL OR m.luggageCapacity = :luggageCapacity)
        AND (:category IS NULL OR m.category = :category)
        AND (:model IS NULL OR m.model = :model)
    """
    )
    fun findModels(
        @Param("model") model: String? = null,
        @Param("modelYear") modelYear: Int? = null,
        @Param("fromYear") fromYear: Int? = null,
        @Param("toYear") toYear: Int? = null,
        @Param("segment") segment: SegmentEnum? = null,
        @Param("numberOfDoors") numberOfDoors: Int? = null,
        @Param("seatingCapacity") seatingCapacity: Int? = null,
        @Param("luggageCapacity") luggageCapacity: Int? = null,
        @Param("category") category: CategoryEnum? = null,
    ): Collection<ModelEntity>

    @Query(
        value = """
        SELECT m 
        FROM ModelEntity m 
        WHERE (:modelYear IS NULL OR m.modelYear = :modelYear)
        AND (:fromYear IS NULL OR m.modelYear >= :fromYear)
        AND (:toYear IS NULL OR m.modelYear <= :toYear)
        AND (:segment IS NULL OR m.segment = :segment)
        AND (:numberOfDoors IS NULL OR m.numberOfDoors = :numberOfDoors)
        AND (:seatingCapacity IS NULL OR m.seatingCapacity = :seatingCapacity)
        AND (:luggageCapacity IS NULL OR m.luggageCapacity = :luggageCapacity)
        AND (:category IS NULL OR m.category = :category)
        AND (:model IS NULL OR m.model = :model)
    """,
        countQuery = """
        SELECT COUNT(m) 
        FROM ModelEntity m 
        WHERE (:modelYear IS NULL OR m.modelYear = :modelYear)
        AND (:fromYear IS NULL OR m.modelYear >= :fromYear)
        AND (:toYear IS NULL OR m.modelYear <= :toYear)
        AND (:segment IS NULL OR m.segment = :segment)
        AND (:numberOfDoors IS NULL OR m.numberOfDoors = :numberOfDoors)
        AND (:seatingCapacity IS NULL OR m.seatingCapacity = :seatingCapacity)
        AND (:luggageCapacity IS NULL OR m.luggageCapacity = :luggageCapacity)
        AND (:category IS NULL OR m.category = :category)
        AND (:model IS NULL OR m.model = :model)
    """
    )
    fun findModels(
        @Param("model") model: String? = null,
        @Param("modelYear") modelYear: Int? = null,
        @Param("fromYear") fromYear: Int? = null,
        @Param("toYear") toYear: Int? = null,
        @Param("segment") segment: SegmentEnum? = null,
        @Param("numberOfDoors") numberOfDoors: Int? = null,
        @Param("seatingCapacity") seatingCapacity: Int? = null,
        @Param("luggageCapacity") luggageCapacity: Int? = null,
        @Param("category") category: CategoryEnum? = null,
        pageable: Pageable
    ): Page<ModelEntity>
}