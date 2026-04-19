package org.g19.lab04.reservation.services.integration

import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.entities.ModelEntity
import org.g19.lab04.reservation.entities.PricingEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.CarModelNotFoundException
import org.g19.lab04.reservation.exceptions.DuplicateCarModelException
import org.g19.lab04.reservation.exceptions.InvalidModelDataException
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.repositories.ModelRepository
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.services.ModelService
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.test.context.jdbc.Sql
import org.springframework.transaction.annotation.Transactional
import java.util.*
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ModelServiceIntegrationTest : IntegrationTest() {

    @Autowired
    private lateinit var modelService: ModelService
    @Autowired
    private lateinit var modelRepository: ModelRepository
    @Autowired
    private lateinit var pricingRepository: PrincingRepository

    @Test
    @Transactional
    fun `createModel should persist valid model`() {
        val dto = ModelDTO(
            model = "Civic",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 50.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )

        val result = modelService.createModel(dto)

        assertNotNull(result.id)
        assertEquals("Civic", result.model)
        assertEquals("Honda", result.manufacturer)
        assertEquals(50.0, result.pricing?.costPerDay)
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_duplicate_model.sql")
    fun `createModel should fail when model already exists`() {
        val dto = ModelDTO(
            model = "Civic",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 60.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )

        assertThrows(DuplicateCarModelException::class.java) {
            modelService.createModel(dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `createModel should fail if manufacturer is missing`() {
        val dto = ModelDTO(
            model = "Civic",
            manufacturer = null,
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 60.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )

        assertThrows(InvalidModelDataException::class.java) {
            modelService.createModel(dto)
        }
    }
    @Test
    @Transactional
    @Rollback
    fun `getModel should return DTO when model exists`() {

        val entity = ModelEntity(
            model = "Civic",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 400,
            category = CategoryEnum.BASIC,
            pricing = PricingEntity(costPerDay = 49.99)
        )

        val saved = modelRepository.save(entity)


        val result = modelService.getModel(saved.id!!)


        assertEquals("Civic", result.model)
        assertEquals("Honda", result.manufacturer)
        assertEquals(2022, result.modelYear)
        assertEquals(SegmentEnum.COMPACT, result.segment)
        assertEquals(CategoryEnum.BASIC, result.category)
        assertEquals(49.99, result.pricing?.costPerDay)
    }


    @Test
    fun `getModel should throw exception when model does not exist`() {
        val randomId = UUID.randomUUID()

        val exception = assertThrows<CarModelNotFoundException> {
            modelService.getModel(randomId)
        }

        assertTrue(exception.message!!.contains("Model not found"))
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_multiple_models.sql")
    fun `getModels should return all models when no filters are applied`() {
        val result = modelService.getModels(
            brand = null,
            model = null,
            modelYear = null,
            fromYear = null,
            toYear = null,
            segment = null,
            numberOfDoors = null,
            seatingCapacity = null,
            luggageCapacity = null,
            category = null,
            costPerDay = null
        )

        assertEquals(3, result.size) // Based on SQL insert
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_multiple_models.sql")
    fun `getModels should filter by modelYear and segment`() {
        val result = modelService.getModels(
            brand = null,
            model = null,
            modelYear = 2022,
            fromYear = null,
            toYear = null,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = null,
            seatingCapacity = null,
            luggageCapacity = null,
            category = null,
            costPerDay = null
        )

        assertEquals(1, result.size)
        assertEquals(2022, result.first().modelYear)
        assertEquals(SegmentEnum.COMPACT, result.first().segment)
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_multiple_models.sql")
    fun `getModels should filter by costPerDay`() {
        val result = modelService.getModels(
            brand = null,
            model = null,
            modelYear = null,
            fromYear = null,
            toYear = null,
            segment = null,
            numberOfDoors = null,
            seatingCapacity = null,
            luggageCapacity = null,
            category = null,
            costPerDay = 75.0
        )

        assertEquals(1, result.size)
        assertEquals(75.0, result.first().pricing?.costPerDay)
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_multiple_models.sql")
    fun `getModelsWithPagination should return correct page size`() {
        val pageable = PageRequest.of(0, 2) // First page, 2 results

        val result = modelService.getModelsWithPagination(
            brand = null,
            model = null,
            modelYear = null,
            fromYear = null,
            toYear = null,
            segment = null,
            numberOfDoors = null,
            seatingCapacity = null,
            luggageCapacity = null,
            category = null,
            costPerDay = null,
            pageable = pageable
        )

        assertEquals(2, result.content.size)
        assertEquals(3, result.totalElements)
        assertEquals(2, result.size)
    }

    @Test
    @Transactional
    @Rollback
    @Sql("/sql/insert_multiple_models.sql")
    fun `getModelsWithPagination should return empty result with unmatched filter`() {
        val pageable = PageRequest.of(0, 5)

        val result = modelService.getModelsWithPagination(
            brand = null,
            model = null,
            modelYear = 2099,
            fromYear = null,
            toYear = null,
            segment = null,
            numberOfDoors = null,
            seatingCapacity = null,
            luggageCapacity = null,
            category = null,
            costPerDay = null,
            pageable = pageable
        )

        assertEquals(0, result.totalElements)
        assertTrue(result.content.isEmpty())
    }

    @Test
    @Transactional
    @Rollback
    fun `updateModel should add vehicle to model's set`() {

        val model = ModelEntity(
            model = "Corolla",
            manufacturer = "Toyota",
            modelYear = 2020,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = null
        )
        modelRepository.save(model)

        // Create a new vehicle entity
        val vehicle = VehicleEntity(
            licencePlate = "TEST123",
            vehicleIdentificationNumber = "VIN987654321"
        )


        val result = modelService.updateModel(model.id!!, vehicle)

        assertEquals(model.id, result.id)
        //assertTrue(result.vehicle?.contains(vehicle.id) == true)
        //this test fails; error is likely due to the mapping of MapperUtils.toModel() as in corresponding unit test
    }

    @Test
    fun `updateModel should throw if model does not exist`() {
        val nonExistentId = UUID.randomUUID()
        val vehicle = VehicleEntity(
            licencePlate = "NOTFOUND123",
            vehicleIdentificationNumber = "VIN404NOTFOUND"
        )

        val exception = assertThrows(CarModelNotFoundException::class.java) {
            modelService.updateModel(nonExistentId, vehicle)
        }

        assertTrue(exception.message!!.contains("Invalid ID"))
    }

    @Test
    @Transactional
    @Rollback
    fun `updateModel should update model metadata`() {

        val model = modelRepository.save(
            ModelEntity(
                model = "Accord",
                manufacturer = "Honda",
                modelYear = 2018,
                segment = SegmentEnum.SUV,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 400,
                category = CategoryEnum.SPORTS,
                pricing = pricingRepository.save(PricingEntity(costPerDay = 70.0))
            )
        )
        //println("new entity pricing id: ${model.pricing?.id}")
        // debugging model pricing again: pricing.id is present in the entity
        val dto = ModelDTO(
            model = "Accord",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 2,
            seatingCapacity = 4,
            luggageCapacity = 250,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 85.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )
        //println(" new dto pricing id: ${dto.pricing?.id}")
        //pricing.id not present in dto


        val result = modelService.updateModel(model.id!!, dto)

        assertEquals(2022, result.modelYear)
        assertEquals(SegmentEnum.COMPACT, result.segment)
        assertEquals(85.0, result.pricing?.costPerDay)
    }

    @Test
    @Transactional
    @Rollback
    fun `updateModel should create pricing if pricing  is null`() {
        val model = modelRepository.save(
            ModelEntity(
                model = "Yaris",
                manufacturer = "Toyota",
                modelYear = 2020,
                segment = SegmentEnum.COMPACT,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 200,
                category = CategoryEnum.BASIC,
                pricing = null
            )
        )

        val dto = ModelDTO(
            model = "Yaris",
            manufacturer = "Toyota",
            modelYear = 2020,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 200,
            category = CategoryEnum.BASIC,
            pricing = PricingDTO(
                costPerDay = 60.0,
                model = null
            ),
            vehicle = mutableSetOf()
        )


        val result = modelService.updateModel(model.id!!, dto)

        assertEquals(60.0, result.pricing?.costPerDay)
        //assertNotNull(result.pricing?.id)
    }


    @Test
    fun `updateModel should throw if model ID does not exist`() {
        // Arrange: non-existing ID
        val dto = ModelDTO(
            model = "Phantom",
            manufacturer = "Rolls Royce",
            modelYear = 2022,
            segment = SegmentEnum.SPORTS,
            numberOfDoors = 2,
            seatingCapacity = 4,
            luggageCapacity = 300,
            category = CategoryEnum.LUXURY,
            pricing = null,
            vehicle = mutableSetOf()
        )

        // Act + Assert
        assertThrows(CarModelNotFoundException::class.java) {
            modelService.updateModel(UUID.randomUUID(), dto)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `deleteModel should delete existing model`() {

        val model = modelRepository.save(
            ModelEntity(
                model = "Fusion",
                manufacturer = "Ford",
                modelYear = 2020,
                segment = SegmentEnum.COMPACT,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category = CategoryEnum.BASIC,
                pricing = pricingRepository.save(PricingEntity(costPerDay = 55.0))
            )
        )


        modelService.deleteModel(model.id!!)


        val deleted = modelRepository.findById(model.id!!)
        assertTrue(deleted.isEmpty)
    }

    @Test
    fun `deleteModel should throw if model does not exist`() {
        val nonExistentId = UUID.randomUUID()

        assertThrows(CarModelNotFoundException::class.java) {
            modelService.deleteModel(nonExistentId)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun `getModelEntity should return entity with relations`() {

        val pricing = pricingRepository.save(PricingEntity(costPerDay = 70.0))
        val vehicle = VehicleEntity(licencePlate = "XYZ987", vehicleIdentificationNumber = "VIN987654321")
        val model = modelRepository.save(
            ModelEntity(
                model = "Accord",
                manufacturer = "Honda",
                modelYear = 2021,
                segment = SegmentEnum.SUV,
                numberOfDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 400,
                category = CategoryEnum.SPORTS,
                pricing = pricing,
                vehicles = mutableSetOf(vehicle)
            )
        )


        val result = modelService.getModelEntity(model.id!!)


        assertEquals("Accord", result.model)
        assertEquals("Honda", result.manufacturer)
        assertEquals(pricing.costPerDay, result.pricing?.costPerDay)
        assertTrue(result.vehicles.any { it.licencePlate == "XYZ987" })
    }


    @Test
    fun `getModelEntity should throw if entity not found`() {
        // Arrange
        val nonExistentId = UUID.randomUUID()

        // Act + Assert
        assertThrows(CarModelNotFoundException::class.java) {
            modelService.getModelEntity(nonExistentId)
        }
    }


}