package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.FeatureDTO
import org.g19.lab04.reservation.entities.FeatureEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidFeatureDataException
import org.g19.lab04.reservation.models.Feature
import org.g19.lab04.reservation.models.Vehicle
import org.g19.lab04.reservation.repositories.FeatureRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class FeatureServiceImpl(
    @Autowired
    private val repository: FeatureRepository
) : FeatureService {
    private val logger = LoggerFactory.getLogger(FeatureServiceImpl::class.java)
    override fun getFeature(id: UUID): FeatureDTO {
        return MapperUtils.toModel(
            repository.findById(id).orElseThrow {
                logger.warn("Can't find feature with id: $id")
                throw InvalidFeatureDataException("invalid id for feature note, id: $id") },
            Feature::class.java
        ).toDto()
    }

    override fun getFeatures(name: String?): Collection<FeatureDTO> {
        var result = repository
            .findFeatureByName(name)
        logger.info("Getting features by name: $name")
        if(result.isEmpty()){
            result = repository.findAll()
        }
        return result.map { MapperUtils.toModel(
            it.also{
                it.vehicle = null
            },
            Feature::class.java).toDto() }
    }

    @Transactional
    override fun addFeature(featureDTO: FeatureDTO, vehicle: VehicleEntity): FeatureDTO {
        val model = Feature(
            name = featureDTO.name,
            vehicle = MapperUtils.toModel(vehicle, Vehicle::class.java)
        )
        val entity = FeatureEntity.getFeature(model, vehicle)
        val saved=repository.save(entity)
        logger.info("Feature added with id: ${saved.id}")
        return MapperUtils.toModel(saved, Feature::class.java).toDto()
    }

    @Transactional
    override fun updateFeature(id: UUID, featureDTO: FeatureDTO): FeatureDTO {
        val entity = repository.findById(id).orElseThrow { throw InvalidFeatureDataException("invalid id for feature note, id: $id") }
        entity.name = featureDTO.name
        val saved=repository.save(entity)
        logger.info("Feature updated with id: ${saved.id}")
        return MapperUtils.toModel(saved, Feature::class.java).toDto()
    }
}