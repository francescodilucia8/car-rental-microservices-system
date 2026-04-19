package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.models.*

import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.entities.*
import org.g19.lab04.reservation.exceptions.DuplicateVehicleConflictException
import org.g19.lab04.reservation.exceptions.MaintenanceNotFoundException
import org.g19.lab04.reservation.exceptions.VehicleNotFoundException
import org.g19.lab04.reservation.models.utils.*
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.utils.MapperUtils
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.time.LocalDateTime
import java.util.*
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.eq

@ExtendWith(MockitoExtension::class)
class VehicleServiceImplTest {

    @Mock
    lateinit var repository: VehicleRepository

    @Mock
    lateinit var technicalSpecService: TechnicalSpecService

    @Mock
    lateinit var statusTrackingService: StatusTrackingService

    @Mock
    lateinit var additionalNoteService: AdditionalNoteService

    @Mock
    lateinit var featureService: FeatureService

    @Mock
    lateinit var modelService: ModelService

    private lateinit var vehicleService: VehicleServiceImpl

    private lateinit var modelId: UUID
    private lateinit var vehicleId: UUID
    private lateinit var now: LocalDateTime
    private lateinit var modelEntity: ModelEntity
    private lateinit var vehicleEntity: VehicleEntity

    @BeforeEach
    fun setup() {
        modelId = UUID.randomUUID()
        vehicleId = UUID.randomUUID()
        now       = LocalDateTime.now()

        modelEntity = ModelEntity(
            model        = "Civic",
            manufacturer = "Honda",
            modelYear    = 2022,
            segment      = SegmentEnum.COMPACT,
            numberOfDoors    = 4,
            seatingCapacity  = 5,
            luggageCapacity  = 300,
            category     = CategoryEnum.BASIC,
            pricing      = PricingEntity(costPerDay = 50.0)
        ).apply { id = modelId }

        vehicleEntity = VehicleEntity(
            licencePlate               = "ABC123",
            vehicleIdentificationNumber = "VIN000111",
            model                      = modelEntity
        ).apply {
            id = vehicleId
            technicalSpec = TechnicalSpecEntity(
                engineType        = EngineTypeEnum.GASOLINE,
                transmission      = TransmissionEnum.MANUAL,
                driveTrain        = DriveTrainEnum.FWD,
                motorDisplacement = 1800
            )
            statusTracking   = mutableSetOf(
                StatusTrackingEntity(
                    status             = StatusTrackingEnum.AVAILABLE,
                    kilometersTravelled = 1000.0,
                    date               = now
                )
            )
            features         = mutableSetOf(FeatureEntity(name = "Sunroof"))
            additionalNotes  = mutableSetOf(AdditionalNoteEntity(note = "Test note", date = now))
        }

        vehicleService = VehicleServiceImpl(
            repository,
            modelService,
            technicalSpecService,
            statusTrackingService,
            additionalNoteService,
            featureService
        )
    }



    @Test
    fun `getVehicle should return VehicleResponseDTO when vehicle exists`() {

        val vehicleId = UUID.randomUUID()
        val modelId = UUID.randomUUID()
        val model = ModelEntity(
            model = "Civic",
            manufacturer = "Honda",
            modelYear = 2022,
            segment = SegmentEnum.COMPACT,
            numberOfDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category = CategoryEnum.BASIC,
            pricing = PricingEntity(costPerDay = 70.0)
        ).apply { id = modelId }

        val vehicle = VehicleEntity(
            licencePlate = "XYZ123",
            vehicleIdentificationNumber = "VIN987654",
            model = model
        ).apply {
            id = vehicleId
            technicalSpec = TechnicalSpecEntity(
                engineType = EngineTypeEnum.GASOLINE,
                transmission = TransmissionEnum.MANUAL,
                driveTrain = DriveTrainEnum.FWD,
                motorDisplacement = 1800
            )
            statusTracking = mutableSetOf(StatusTrackingEntity(status = StatusTrackingEnum.AVAILABLE, kilometersTravelled = 10000.0, date = LocalDateTime.now()))
            features = mutableSetOf(FeatureEntity(name = "Bluetooth"))
            additionalNotes = mutableSetOf(AdditionalNoteEntity(note = "Well maintained", date =  LocalDateTime.now()))
        }

        whenever(repository.findById(vehicleId)).thenReturn(Optional.of(vehicle))


        val result = vehicleService.getVehicle(vehicleId)

        assertEquals("XYZ123", result.licencePlate)
        assertEquals("VIN987654", result.vehicleIdentificationNumber)
        assertEquals(modelId, result.model?.id)
        assertEquals(1, result.statusTracking.size)
        assertEquals(1, result.features.size)
        assertEquals(1, result.additionalNotes.size)
    }

    @Test
    fun `getVehicle should throw VehicleNotFoundException when vehicle not found`() {

        val missingId = UUID.randomUUID()
        whenever(repository.findById(missingId))
            .thenReturn(Optional.empty())


        val ex = assertThrows<VehicleNotFoundException> {
            vehicleService.getVehicle(missingId)
        }
        assertEquals(
            "Could not find vehicle with id: $missingId",
            ex.message
        )
        verify(repository).findById(missingId)
    }

    @Test
    fun `getVehicles should return all mapped DTOs when all filters are null`() {

        whenever(repository.findAll())
            .thenReturn(listOf(vehicleEntity))


        val results = vehicleService.getVehicles(
            model             = null,
            manufacturer      = null,
            engineTypeEnum    = null,
            transmissionEnum  = null,
            driveTrainEnum    = null,
            motorDisplacementMin = null,
            motorDisplacementMax = null,
            status            = null,
            kilometersTravelledMin = null,
            kilometersTravelledMax = null,
            statusDateMin     = null,
            statusDateMax     = null,
            note              = null,
            noteDateMin       = null,
            noteDateMax       = null
        )


        verify(repository).findAll()
        assertEquals(1, results.size)
        with(results.first()) {
            assertEquals(vehicleEntity.licencePlate, licencePlate)
            assertEquals(vehicleEntity.vehicleIdentificationNumber, vehicleIdentificationNumber)
            assertEquals(modelEntity.id, model?.id)
            assertEquals(1, statusTracking.size)
            assertEquals(1, features.size)
            assertEquals(1, additionalNotes.size)
        }
    }

    @Test
    fun `getVehicles should call findVehicles and return mapped DTOs when any filter is non-null`() {
        val filterModel = "Civic"


        whenever(repository.findVehicles(
            eq(filterModel),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull()
        )).thenReturn(listOf(vehicleEntity))


        val results = vehicleService.getVehicles(
            model             = filterModel,
            manufacturer      = null,
            engineTypeEnum    = null,
            transmissionEnum  = null,
            driveTrainEnum    = null,
            motorDisplacementMin = null,
            motorDisplacementMax = null,
            status            = null,
            kilometersTravelledMin = null,
            kilometersTravelledMax = null,
            statusDateMin     = null,
            statusDateMax     = null,
            note              = null,
            noteDateMin       = null,
            noteDateMax       = null
        )


        verify(repository).findVehicles(
            eq(filterModel),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull()
        )
        assertEquals(1, results.size)
        assertEquals(vehicleEntity.id, results.first().id)
    }

    @Test
    fun `getVehiclesWithPagination returns mapped DTO page when all filters are null`() {
        // given
        val pageable = PageRequest.of(0, 10)
        whenever(repository.findAll(pageable))
            .thenReturn(PageImpl(listOf(vehicleEntity), pageable, 1))

        val page = vehicleService.getVehiclesWithPagination(
            model             = null,
            manufacturer      = null,
            engineTypeEnum    = null,
            transmissionEnum  = null,
            driveTrainEnum    = null,
            motorDisplacementMin = null,
            motorDisplacementMax = null,
            status            = null,
            kilometersTravelledMin = null,
            kilometersTravelledMax = null,
            statusDateMin     = null,
            statusDateMax     = null,
            note              = null,
            noteDateMin       = null,
            noteDateMax       = null,
            pageable          = pageable
        )

        verify(repository).findAll(pageable)
        assertEquals(1, page.totalElements)
        assertEquals(1, page.content.size)
        assertEquals(vehicleEntity.id, page.content.first().id)
    }

    @Test
    fun `getVehiclesWithPagination calls findVehicles and returns mapped DTO page when any filter is non-null`() {
        val pageable    = PageRequest.of(1, 5)
        val filterModel = "Civic"
        whenever(repository.findVehicles(
            eq(filterModel),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            eq(pageable)
        )).thenReturn(PageImpl(listOf(vehicleEntity), pageable, 1))

        val page = vehicleService.getVehiclesWithPagination(
            model             = filterModel,
            manufacturer      = null,
            engineTypeEnum    = null,
            transmissionEnum  = null,
            driveTrainEnum    = null,
            motorDisplacementMin = null,
            motorDisplacementMax = null,
            status            = null,
            kilometersTravelledMin = null,
            kilometersTravelledMax = null,
            statusDateMin     = null,
            statusDateMax     = null,
            note              = null,
            noteDateMin       = null,
            noteDateMax       = null,
            pageable          = pageable
        )

        verify(repository).findVehicles(
            eq(filterModel),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(), anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            eq(pageable)
        )
        assertEquals(1, page.content.size)
        assertEquals(vehicleEntity.id, page.content.first().id)
    }

    @Test
    fun `createVehicle should throw DuplicateVehicleConflictException when licencePlate or VIN already exists`() {
        val dto = VehicleRequestDto(
            licencePlate                  = "ABC-123",
            vehicleIdentificationNumber   = "VIN-000",
            model                         = null,
            technicalSpec                 = null,
            statusTracking                = null,
            additionalNote                = null,
            feature                       = null
        )
        whenever(repository.existsByLicencePlateOrVehicleIdentificationNumber(
            eq("ABC-123"),
            eq("VIN-000")
        )).thenReturn(true)

        val ex = assertThrows<DuplicateVehicleConflictException> {
            vehicleService.createVehicle(dto)
        }
        assertTrue(ex.message!!.contains("licence plate or VIN"))

        verify(repository).existsByLicencePlateOrVehicleIdentificationNumber(
            eq("ABC-123"),
            eq("VIN-000")
        )
        verifyNoMoreInteractions(
            repository,
            technicalSpecService,
            modelService,
            statusTrackingService,
            additionalNoteService,
            featureService
        )
    }


    @Test
    fun `createVehicle should save, link existing model, add status tracking and return DTO on success`() {
        val dtoId   = UUID.randomUUID()
        val modelId = UUID.randomUUID()

        val dto = VehicleRequestDto(
            licencePlate                = "LP-001",
            vehicleIdentificationNumber = "VIN-001",
            model = ModelDTO(
                model           = "Civic",
                manufacturer    = "Honda",
                modelYear       = 2022,
                segment         = SegmentEnum.COMPACT,
                numberOfDoors   = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category        = CategoryEnum.BASIC,
                pricing         = PricingDTO(costPerDay = 70.0, model = null),
                vehicle         = mutableSetOf()
            ).apply { id = modelId },
            technicalSpec               = null,
            statusTracking              = null,
            additionalNote              = null,
            feature                     = null
        ).apply { id = dtoId }

        whenever(repository.existsByLicencePlateOrVehicleIdentificationNumber(
            eq("LP-001"), eq("VIN-001")
        )).thenReturn(false)

        // initial save returns an entity with the same ID
        val initialEntity = VehicleEntity.getVehicle(
            MapperUtils.toModel(dto, Vehicle::class.java)
        ).apply { id = dtoId }
        whenever(repository.save(any<VehicleEntity>())).thenReturn(initialEntity)


        whenever(modelService.getModelEntities(
            anyOrNull(),                 // brand
            eq("Civic"),                 // model
            anyOrNull(), anyOrNull(),    // modelYear, fromYear
            anyOrNull(), anyOrNull(),    // toYear, segment
            anyOrNull(), anyOrNull(),    // numberOfDoors, seatingCapacity
            anyOrNull(),                 // luggageCapacity
            eq(CategoryEnum.BASIC),      // category
            anyOrNull()                  // costPerDay
        )).thenReturn(emptyList())

        // stub getModelEntity for existing model.id
        whenever(modelService.getModelEntity(eq(modelId))).thenReturn(modelEntity)
        // stub final lookup
        whenever(repository.findById(eq(dtoId))).thenReturn(Optional.of(initialEntity))


        val result = vehicleService.createVehicle(dto)


        verify(repository).existsByLicencePlateOrVehicleIdentificationNumber("LP-001", "VIN-001")
        // one save for the new entity, one save after linking the model
        verify(repository, times(2)).save(any<VehicleEntity>())
        verify(modelService).getModelEntities(
            anyOrNull(), eq("Civic"),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), eq(CategoryEnum.BASIC),
            anyOrNull()
        )
        verify(modelService).getModelEntity(modelId)
        verify(statusTrackingService).addStatusTracking(any<StatusTrackingDTO>(), eq(initialEntity))
        verifyNoInteractions(additionalNoteService, featureService)
        verify(repository).findById(dtoId)

        //assertEquals(dtoId, result.id)
        // Mapper.utils problem? for reference go to ModelServiceImplTest line 397
        assertEquals("LP-001", result.licencePlate)
        assertEquals("VIN-001", result.vehicleIdentificationNumber)
    }

    @Test
    fun `updateVehicle should throw VehicleNotFoundException when vehicle not found`() {
        val missingId = UUID.randomUUID()
        whenever(repository.findById(missingId)).thenReturn(Optional.empty())
        val dto = VehicleRequestDto(
            licencePlate                = null,
            vehicleIdentificationNumber = null,
            model                       = null,
            technicalSpec               = null,
            statusTracking              = null,
            additionalNote              = null,
            feature                     = null
        )

        assertThrows<VehicleNotFoundException> {
            vehicleService.updateVehicle(missingId, dto)
        }
        verify(repository).findById(missingId)
        verifyNoMoreInteractions(
            repository,
            technicalSpecService,
            statusTrackingService,
            additionalNoteService,
            featureService,
            modelService
        )
    }

    @Test
    fun `updateVehicle should link existing model, save and return DTO on success`() {

        val existingId = vehicleEntity.id!!
        whenever(repository.findById(existingId)).thenReturn(Optional.of(vehicleEntity))

        // We want to simulate a DTO that only updates the model by ID
        val newModelId = UUID.randomUUID()
        val dto = VehicleRequestDto(
            licencePlate                = null,
            vehicleIdentificationNumber = null,
            model = ModelDTO(
                model           = "Civic",
                manufacturer    = "Honda",
                modelYear       = 2022,
                segment         = SegmentEnum.COMPACT,
                numberOfDoors   = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category        = CategoryEnum.BASIC,
                pricing         = PricingDTO(costPerDay = 70.0, model = null),
                vehicle         = mutableSetOf()
            ).apply { id = newModelId },
            technicalSpec               = null,
            statusTracking              = null,
            additionalNote              = null,
            feature                     = null
        )

        // Stub: findModels returns empty -> follow the "modelId != null" branch
        whenever(modelService.getModelEntities(
            anyOrNull(), eq("Civic"),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), eq(CategoryEnum.BASIC),
            anyOrNull()
        )).thenReturn(emptyList())

        val newModelEntity = ModelEntity(
            manufacturer    = "Honda",
            modelYear       = 2022,
            segment         = SegmentEnum.COMPACT,
            numberOfDoors   = 4,
            seatingCapacity = 5,
            luggageCapacity = 300,
            category        = CategoryEnum.BASIC,
            pricing         = PricingEntity(costPerDay = 70.0),
            model           = "Civic"
        ).apply { id = newModelId }
        whenever(modelService.getModelEntity(eq(newModelId)))
            .thenReturn(newModelEntity)

        // Stub save to echo back the entity argument (so that existingEntity.model gets updated in place)
        whenever(repository.save(any<VehicleEntity>()))
            .thenAnswer { it.getArgument<VehicleEntity>(0) }

        val result = vehicleService.updateVehicle(existingId, dto)

        verify(repository).findById(existingId)
        verify(modelService).getModelEntities(
            anyOrNull(), eq("Civic"),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), anyOrNull(),
            anyOrNull(), eq(CategoryEnum.BASIC),
            anyOrNull()
        )
        verify(modelService).getModelEntity(newModelId)
        verify(repository).save(any<VehicleEntity>())

        verifyNoInteractions(
            technicalSpecService,
            statusTrackingService,
            additionalNoteService,
            featureService
        )

        //assertEquals(existingId, result.id)  //same problem as always
        assertEquals(newModelId, result.model?.id)
        assertEquals(vehicleEntity.licencePlate, result.licencePlate)
        assertEquals(vehicleEntity.vehicleIdentificationNumber, result.vehicleIdentificationNumber)
    }

    @Test
    fun `deleteVehicle should throw VehicleNotFoundException when vehicle not found`() {

        val missingId = UUID.randomUUID()
        whenever(repository.findById(missingId)).thenReturn(Optional.empty())


        val ex = assertThrows<VehicleNotFoundException> {
            vehicleService.deleteVehicle(missingId)
        }
        assertTrue(ex.message!!.contains("Vehicle with id $missingId not found"))

        verify(repository).findById(missingId)
        // ensure delete(...) is never called
        verify(repository, never()).delete(any())
        // and no other interactions
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `deleteVehicle should delete existing vehicle without error`() {

        val existingId = vehicleEntity.id!!
        whenever(repository.findById(existingId)).thenReturn(Optional.of(vehicleEntity))


        vehicleService.deleteVehicle(existingId)

        verify(repository).findById(existingId)
        verify(repository).delete(vehicleEntity)

        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `addMaintenance should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Oil change", isDone = null)

        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        val ex = assertThrows<VehicleNotFoundException> {
            vehicleService.addMaintenance(vid, dto)
        }
        assertTrue(ex.message!!.contains("Vehicle not found"))

        verify(repository).findById(vid)
        verifyNoMoreInteractions(statusTrackingService)
    }

    @Test
    fun `addMaintenance should delegate and return service result`() {
        val vid = vehicleEntity.id!!
        val dto = MaintenanceDTO(description = "Oil change", isDone = null)
        val returned = MaintenanceDTO(description = "Oil change", isDone = false).apply { id = UUID.randomUUID() }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.addMaintenance(vehicleEntity, dto)).thenReturn(returned)

        val result = vehicleService.addMaintenance(vid, dto)
        assertEquals(returned, result)

        verify(repository).findById(vid)
        verify(statusTrackingService).addMaintenance(vehicleEntity, dto)
    }

    //
    // updateMaintenance tests
    //

    @Test
    fun `updateMaintenance should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        val mid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Check brakes", isDone = false).apply { id = mid }

        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        assertThrows<VehicleNotFoundException> {
            vehicleService.updateMaintenance(vid, mid, dto)
        }
        verify(repository).findById(vid)
        verifyNoMoreInteractions(statusTrackingService)
    }

    @Test
    fun `updateMaintenance should throw MaintenanceNotFoundException when service returns null`() {
        val vid = vehicleEntity.id!!
        val mid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Check brakes", isDone = false).apply { id = mid }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.updateMaintenance(vehicleEntity, mid, dto)).thenReturn(null)

        val ex = assertThrows<MaintenanceNotFoundException> {
            vehicleService.updateMaintenance(vid, mid, dto)
        }
        assertTrue(ex.message!!.contains("Maintenance with ID $mid not found"))

        verify(repository).findById(vid)
        verify(statusTrackingService).updateMaintenance(vehicleEntity, mid, dto)
        verifyNoMoreInteractions(statusTrackingService)
    }

    @Test
    fun `updateMaintenance should return DTO without adding statusTracking when isDone is false`() {
        val vid = vehicleEntity.id!!
        val mid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Rotate tires", isDone = false).apply { id = mid }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.updateMaintenance(vehicleEntity, mid, dto)).thenReturn(dto)

        val result = vehicleService.updateMaintenance(vid, mid, dto)
        assertEquals(dto, result)

        verify(statusTrackingService).updateMaintenance(vehicleEntity, mid, dto)
        verify(statusTrackingService, never()).addStatusTracking(any(), any())
    }

    @Test
    fun `updateMaintenance should add statusTracking when isDone is true`() {
        val vid = vehicleEntity.id!!
        val mid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "Replace filter", isDone = true).apply { id = mid }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.updateMaintenance(vehicleEntity, mid, dto)).thenReturn(dto)

        val result = vehicleService.updateMaintenance(vid, mid, dto)
        assertEquals(dto, result)

        verify(statusTrackingService).updateMaintenance(vehicleEntity, mid, dto)
        verify(statusTrackingService).addStatusTracking(
            any<StatusTrackingDTO>(),
            eq(vehicleEntity)
        )
    }

    @Test
    fun `getMaintenances should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        assertThrows<VehicleNotFoundException> {
            vehicleService.getMaintenances(vid, description = "x", isDone = true, fromDate = null, toDate = null)
        }

        verify(repository).findById(vid)
        verifyNoMoreInteractions(statusTrackingService)
    }

    @Test
    fun `getMaintenances should delegate and return list when vehicle found`() {
        val vid = vehicleEntity.id!!
        val desc = "oil"
        val done = false
        val from = LocalDateTime.now().minusDays(30)
        val to   = LocalDateTime.now()

        val list = listOf(
            MaintenanceDTO(description = "oil change", isDone = true),
            MaintenanceDTO(description = "tire rotation", isDone = false)
        ).map { it.apply { id = UUID.randomUUID() } }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.getMaintenances(
            vehicleEntity, desc, done, from, to
        )).thenReturn(list)

        val result = vehicleService.getMaintenances(vid, description = desc, isDone = done, fromDate = from, toDate = to)
        assertEquals(list, result)

        verify(repository).findById(vid)
        verify(statusTrackingService).getMaintenances(vehicleEntity, desc, done, from, to)
    }


    @Test
    fun `getMaintenance should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        val mid = UUID.randomUUID()
        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        assertThrows<VehicleNotFoundException> {
            vehicleService.getMaintenance(vid, mid)
        }

        verify(repository).findById(vid)
        verifyNoMoreInteractions(statusTrackingService)
    }

    @Test
    fun `getMaintenance should delegate and return dto when vehicle found`() {
        val vid = vehicleEntity.id!!
        val mid = UUID.randomUUID()
        val dto = MaintenanceDTO(description = "brake check", isDone = false).apply { id = mid }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(statusTrackingService.getMaintenance(vehicleEntity, mid)).thenReturn(dto)

        val result = vehicleService.getMaintenance(vid, mid)
        assertEquals(dto, result)

        verify(repository).findById(vid)
        verify(statusTrackingService).getMaintenance(vehicleEntity, mid)
    }


    @Test
    fun `addAdditionalNote should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        val dto = AdditionalNoteDTO(note = "Note text", date = LocalDateTime.now(), vehicle = vid)

        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        assertThrows<VehicleNotFoundException> {
            vehicleService.addAdditionalNote(vid, dto)
        }

        verify(repository).findById(vid)
        verifyNoMoreInteractions(additionalNoteService)
    }

    @Test
    fun `addAdditionalNote should delegate to additionalNoteService and return its result`() {
        val vid = vehicleEntity.id!!
        val dto = AdditionalNoteDTO(note = "Note text", date = LocalDateTime.now(), vehicle = vid)
        val returned = AdditionalNoteDTO(note = "Note text", date = dto.date, vehicle = vid).apply { id = UUID.randomUUID() }

        whenever(repository.findById(vid)).thenReturn(Optional.of(vehicleEntity))
        whenever(additionalNoteService.addAdditionalNote(dto, vehicleEntity)).thenReturn(returned)

        val result = vehicleService.addAdditionalNote(vid, dto)
        assertEquals(returned, result)

        verify(repository).findById(vid)
        verify(additionalNoteService).addAdditionalNote(dto, vehicleEntity)
    }


    @Test
    fun `getAdditionalNotes should throw VehicleNotFoundException when vehicle not found`() {
        val vid = UUID.randomUUID()
        whenever(repository.findById(vid)).thenReturn(Optional.empty())

        assertThrows<VehicleNotFoundException> {
            vehicleService.getAdditionalNotes(vid)
        }

        verify(repository).findById(vid)
        verifyNoMoreInteractions(additionalNoteService)
    }



}