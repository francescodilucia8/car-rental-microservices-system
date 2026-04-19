package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.PricingEntity
import org.g19.lab04.reservation.exceptions.PricingNotFoundException
import org.g19.lab04.reservation.models.Pricing
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class PricingServiceImpl(
    @Autowired
    private val repository: PrincingRepository
) : PricingService {
    private val logger = LoggerFactory.getLogger(PricingServiceImpl::class.java)
    override fun getPricing(id: UUID): PricingDTO {
        return MapperUtils.toModel(
            repository.findById(id).orElseThrow {
                logger.warn("No pricing found for ID: $id")
                throw PricingNotFoundException("invalid id for pricing note, id: $id") },
            Pricing::class.java
        ).toDto()
    }

    override fun getPricing(costPerDay: Double?): Collection<PricingDTO> {
        logger.info("Getting pricing by costPerDay: $costPerDay")
        return repository
            .findPricing(costPerDay)
            .map { MapperUtils.toModel(it, Pricing::class.java).toDto() }
    }

    override fun getPricingEntity(id: UUID): PricingEntity? {
        return repository.findById(id).orElseThrow {
            logger.warn("No pricing entity found for ID: $id")
            throw PricingNotFoundException("pricing not found, id: $id") }
    }

    @Transactional
    override fun addPricing(dto: PricingDTO): PricingDTO {
        val pricing = Pricing(
            costPerDay = dto.costPerDay
        )
        val entity = PricingEntity.getPricing(pricing)
        val saved=repository.save(entity)
        logger.info("Pricing added with id: ${saved.id}")
        return MapperUtils.toModel(saved, Pricing::class.java).toDto()
    }

    @Transactional
    override fun updatePricing(id: UUID, dto: PricingDTO): PricingDTO {
        val entity = repository.findById(id).orElseThrow { throw PricingNotFoundException("invalid id for pricing note, id: $id") }
        entity.costPerDay = dto.costPerDay
        val saved=repository.save(entity)
        logger.info("Pricing updated with id: ${saved.id}")
        return MapperUtils.toModel(saved, Pricing::class.java).toDto()
    }
}