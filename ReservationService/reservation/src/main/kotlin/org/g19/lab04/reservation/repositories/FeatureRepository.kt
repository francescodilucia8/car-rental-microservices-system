package org.g19.lab04.reservation.repositories

import org.g19.lab04.reservation.entities.FeatureEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface FeatureRepository: JpaRepository<FeatureEntity, UUID> {

    @Query(
        "SELECT feature " +
                "FROM FeatureEntity feature " +
                "WHERE (:name IS NULL OR feature.name LIKE %:name%)"
    )
    fun findFeatureByName(@Param("name") name: String? = null): Collection<FeatureEntity>
}