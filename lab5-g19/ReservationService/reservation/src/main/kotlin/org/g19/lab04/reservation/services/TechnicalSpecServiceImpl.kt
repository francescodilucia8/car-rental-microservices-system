package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.exceptions.InvalidTechSpecDataException
import org.g19.lab04.reservation.exceptions.TechSpecNotFoundException
import org.g19.lab04.reservation.models.TechnicalSpec
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.repositories.TechnicalSpecRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class TechnicalSpecServiceImpl(
    @Autowired
    private val repository: TechnicalSpecRepository
) : TechnicalSpecService {
    private val  logger = LoggerFactory.getLogger(TechnicalSpecServiceImpl::class.java)
    override fun getTechnicalSpec(id: UUID): TechnicalSpecDTO? {
        return MapperUtils.toModel(
            repository
                .findById(id)
                .orElseThrow{
                    logger.warn("Failed to get Technical spec with id: $id")
                    throw InvalidTechSpecDataException("invalid id for technical spec note, id: $id") },
            TechnicalSpec::class.java
        ).toDto()
    }

    override fun getTechnicalSpecEntity(id: UUID): TechnicalSpecEntity {
        logger.info("Getting technical spec entity with id: $id")
        return repository.findById(id).orElseThrow{ throw TechSpecNotFoundException("technical spec note not found, id: $id") }
    }

    override fun getTechnicalSpecs(
        engineType: EngineTypeEnum?,
        transmission: TransmissionEnum?,
        driveTrain: DriveTrainEnum?,
        motorDisplacement: Int?,
        motorDisplacementMin: Int?,
        motorDisplacementMax: Int?
    ): Collection<TechnicalSpecDTO> {
        logger.info("Getting technical specs with parameters $engineType, transmission $transmission...")
        return repository
            .findTechnicalSpec(
                engineType,
                transmission,
                driveTrain,
                motorDisplacement,
                motorDisplacementMin,
                motorDisplacementMax
            ).map { MapperUtils.toModel(it, TechnicalSpec::class.java).toDto() }
    }

    @Transactional
    override fun createTechnicalSpec(dto: TechnicalSpecDTO): TechnicalSpecDTO {
        dto.id?.let{
            throw InvalidTechSpecDataException("id should not be present while creating a new technical spec")
        }
        val model = MapperUtils.toModel(dto, TechnicalSpec::class.java)
        val entity = TechnicalSpecEntity.getTechnicalSpec(model)
        val saved = repository.save(entity)
        logger.info("Created technical spec with id: ${saved.id}")
        return MapperUtils.toModel(
            saved,
            TechnicalSpec::class.java
        ).toDto()
    }

    @Transactional
    override fun updateTechnicalSpec(id: UUID, dto: TechnicalSpecDTO): TechnicalSpecDTO {
        val entity = repository.findById(id).orElseThrow{ throw InvalidTechSpecDataException("invalid id for technical spec note, id: $id") }
        entity.engineType = dto.engineType
        entity.transmission = dto.transmission
        entity.driveTrain = dto.driveTrain
        entity.motorDisplacement = dto.motorDisplacement
        val  saved = repository.save(entity)
        logger.info("Updated technical spec with id: ${saved.id}")
        return MapperUtils.toModel(saved, TechnicalSpec::class.java).toDto()
    }
}