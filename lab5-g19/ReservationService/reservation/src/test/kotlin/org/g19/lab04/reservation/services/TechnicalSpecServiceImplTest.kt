package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.g19.lab04.reservation.exceptions.InvalidTechSpecDataException
import org.g19.lab04.reservation.models.utils.DriveTrainEnum
import org.g19.lab04.reservation.models.utils.EngineTypeEnum
import org.g19.lab04.reservation.models.utils.TransmissionEnum
import org.g19.lab04.reservation.repositories.TechnicalSpecRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.whenever
import java.util.*

@ExtendWith(MockitoExtension::class)
class TechnicalSpecServiceImplTest {

    @Mock
    lateinit var repository: TechnicalSpecRepository

    @InjectMocks
    lateinit var technicalSpecService: TechnicalSpecServiceImpl

    @Test
    fun `getTechnicalSpec should return DTO when found`() {
        val id = UUID.randomUUID()
        val entity = TechnicalSpecEntity(
            engineType = EngineTypeEnum.ELECTRIC,
            transmission = TransmissionEnum.AUTOMATIC,
            driveTrain = DriveTrainEnum.AWD,
            motorDisplacement = 2000
        ).apply { this.id = id }

        whenever(repository.findById(id)).thenReturn(Optional.of(entity))

        val result = technicalSpecService.getTechnicalSpec(id)

        assertNotNull(result)
        assertEquals(EngineTypeEnum.ELECTRIC, result?.engineType)
    }

    @Test
    fun `getTechnicalSpec should throw when not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        assertThrows<InvalidTechSpecDataException> {
            technicalSpecService.getTechnicalSpec(id)
        }
    }

    @Test
    fun `getTechnicalSpecs should return list of DTOs with filters`() {
        val entity = TechnicalSpecEntity(
            engineType = EngineTypeEnum.DIESEL,
            transmission = TransmissionEnum.MANUAL,
            driveTrain = DriveTrainEnum.FWD,
            motorDisplacement = 1500
        )
        whenever(repository.findTechnicalSpec(anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull())).thenReturn(listOf(entity))

        val results = technicalSpecService.getTechnicalSpecs(null, null, null, null, null, null)

        assertEquals(1, results.size)
    }

    @Test
    fun `createTechnicalSpec should save and return DTO`() {
        val dto = TechnicalSpecDTO(
            engineType = EngineTypeEnum.ELECTRIC,
            transmission = TransmissionEnum.AUTOMATIC,
            driveTrain = DriveTrainEnum.FWD,
            motorDisplacement = 0,
            vehicle = null
        )

        whenever(repository.save(any<TechnicalSpecEntity>())).thenAnswer { invocation ->
            invocation.getArgument<TechnicalSpecEntity>(0).apply { id = UUID.randomUUID() }
        }

        val result = technicalSpecService.createTechnicalSpec(dto)

        assertNotNull(result.id)
        assertEquals(dto.engineType, result.engineType)
        assertEquals(dto.transmission, result.transmission)
        assertEquals(dto.driveTrain, result.driveTrain)
        assertEquals(dto.motorDisplacement, result.motorDisplacement)
    }

    @Test
    fun `createTechnicalSpec should throw if ID is provided`() {
        val dto = TechnicalSpecDTO(
            engineType = EngineTypeEnum.DIESEL,
            transmission = TransmissionEnum.AUTOMATIC,
            driveTrain = DriveTrainEnum.FWD,
            motorDisplacement = 1600,
            vehicle = null
        ).apply { id = UUID.randomUUID() }

        assertThrows<InvalidTechSpecDataException> {
            technicalSpecService.createTechnicalSpec(dto)
        }
    }

    @Test
    fun `updateTechnicalSpec should update and return DTO`() {
        val id = UUID.randomUUID()
        val existingEntity = TechnicalSpecEntity(
            engineType = EngineTypeEnum.GASOLINE,
            transmission = TransmissionEnum.MANUAL,
            driveTrain = DriveTrainEnum.RWD,
            motorDisplacement = 2000
        ).apply { this.id = id }

        val updatedDto = TechnicalSpecDTO(
            engineType = EngineTypeEnum.ELECTRIC,
            transmission = TransmissionEnum.AUTOMATIC,
            driveTrain = DriveTrainEnum.FWD,
            motorDisplacement = 0,
            vehicle = null
        )

        whenever(repository.findById(id)).thenReturn(Optional.of(existingEntity))
        whenever(repository.save(any<TechnicalSpecEntity>())).thenAnswer { invocation ->
            invocation.getArgument<TechnicalSpecEntity>(0).apply { this.id = id }
        }

        val result = technicalSpecService.updateTechnicalSpec(id, updatedDto)

        assertNotNull(result.id)
        assertEquals(updatedDto.engineType, result.engineType)
        assertEquals(updatedDto.transmission, result.transmission)
        assertEquals(updatedDto.driveTrain, result.driveTrain)
        assertEquals(updatedDto.motorDisplacement, result.motorDisplacement)
    }

    @Test
    fun `updateTechnicalSpec should throw if spec not found`() {
        val id = UUID.randomUUID()
        val dto = TechnicalSpecDTO(
            engineType = EngineTypeEnum.DIESEL,
            transmission = TransmissionEnum.MANUAL,
            driveTrain = DriveTrainEnum.RWD,
            motorDisplacement = 1400,
            vehicle = null
        )

        whenever(repository.findById(id)).thenReturn(Optional.empty())

        assertThrows<InvalidTechSpecDataException> {
            technicalSpecService.updateTechnicalSpec(id, dto)
        }
    }
}
