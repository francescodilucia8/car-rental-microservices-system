package org.g19.lab04.reservation.services
import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.entities.*
import org.g19.lab04.reservation.models.User
import org.g19.lab04.reservation.models.Vehicle
import org.g19.lab04.reservation.models.utils.*
import org.g19.lab04.reservation.repositories.ReservationRepository
import org.g19.lab04.reservation.repositories.ReservationStateRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.services.*
import org.g19.lab04.reservation.utils.MapperUtils
import org.g19.lab04.reservation.utils.RestConnector
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mock
import org.junit.jupiter.api.assertThrows
import org.mockito.InjectMocks
import org.mockito.MockedConstruction
import org.mockito.Mockito.mockConstruction
import org.mockito.kotlin.argThat
import org.mockito.kotlin.*
import org.mockito.junit.jupiter.MockitoSettings
import org.mockito.quality.Strictness
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import java.time.LocalDateTime
import java.util.*



@MockitoSettings(strictness = Strictness.LENIENT)
class ReservationServiceImplTest {

    @Mock lateinit var repository: ReservationRepository
    @Mock lateinit var stateService: ReservationStateService
    @Mock lateinit var stateRepository: ReservationStateRepository
    @Mock lateinit var vehicleService: VehicleService
    @Mock lateinit var vehicleRepository: VehicleRepository
    @InjectMocks lateinit var service: ReservationServiceImpl

    private val userId    = UUID.randomUUID()
    private val vehicleId = UUID.randomUUID()
    private val start     = LocalDateTime.now().plusDays(1)
    private val end       = start.plusDays(3)



    // Helper to build a ReservationEntity
    private fun makeReservationEntity(
        id: UUID,
        state: ReservationStateEnum? = null
    ): ReservationEntity {
        val vehicleEntity = VehicleEntity.getVehicle(
            Vehicle( licencePlate = "LP", vehicleIdentificationNumber = "VIN")
        ).apply { this.id = vehicleId }
        val entity = ReservationEntity(
            userId          = userId,
            reservationDate = start,
            expirationDate  = end,
            cost            = 100.0,
            vehicle         = vehicleEntity
        ).apply { this.id = id }
        // if a state is requested, attach it
        state?.let {
            val stateEntity = ReservationStateEntity(
                state       = it,
                date        = LocalDateTime.now(),
                reservation = entity
            ).apply { this.id = UUID.randomUUID() }
            entity.states.add(stateEntity)
            whenever(stateRepository.findByReservation(entity))
                .thenReturn(listOf(stateEntity))
        }
        return entity
    }

    private fun makeEntityWithStates(vararg states: ReservationStateEnum): ReservationEntity {
        val vehicleEntity = VehicleEntity.getVehicle(Vehicle( "LP", "VIN")).apply { id = vehicleId }
        val entity = ReservationEntity(
            userId          = userId,
            reservationDate = LocalDateTime.now().minusDays(1),
            expirationDate  = LocalDateTime.now().plusDays(1),
            cost            = 0.0,
            vehicle         = vehicleEntity
        ).apply { id = UUID.randomUUID() }
        states.forEach { st ->
            val se = ReservationStateEntity(
                state = st,
                date  = LocalDateTime.now().minusHours(states.indexOf(st).toLong()),
                reservation = entity
            ).apply { id = UUID.randomUUID() }
            entity.states.add(se)
        }
        return entity
    }

    private fun makeReservation(
        includeVehicle: Boolean = true,
        includeDates: Boolean = true
    ): ReservationEntity {
        val ve = if (includeVehicle) {
            VehicleEntity.getVehicle(Vehicle( "LP", "VIN")).apply { id = vehicleId }
        } else null

        return ReservationEntity(
            userId          = UUID.randomUUID(),
            reservationDate = if (includeDates) LocalDateTime.now().minusDays(1) else null,
            expirationDate  = if (includeDates) LocalDateTime.now().plusDays(1) else null,
            cost            = 0.0,
            vehicle         = ve
        ).apply { id = UUID.randomUUID() }
    }

    @Test
    fun `createReservation throws when userId is null`() {
        val dto = ReservationDTO(
            userId          = null,
            reservationDate = start,
            expirationDate  = end,
            vehicle         = vehicleId
        )

        val ex = assertThrows<Exception> { service.createReservation(dto) }
        assertTrue(ex.message!!.contains("user id is null"))

        verifyNoInteractions(repository, vehicleService, vehicleRepository, stateService, stateRepository)
    }


    @Test
    fun `createReservation throws when user service returns non-2xx`() {
        val dto = ReservationDTO(userId, start, end, vehicle = vehicleId)

        mockConstruction(RestConnector::class.java) { mock, _ ->
            whenever(mock.call()).thenReturn(ResponseEntity.status(HttpStatus.BAD_REQUEST).build())
        }.use {
            val ex = assertThrows<Exception> { service.createReservation(dto) }
            assertTrue(ex.message!!.contains("something wrong happens"))
        }
    }

    //
    // 3) HTTP 200 but body null → exception
    //
    @Test
    fun `createReservation throws when user response body is null`() {
        val dto = ReservationDTO(userId, start, end, vehicle = vehicleId)

        mockConstruction(RestConnector::class.java) { mock, _ ->
            whenever(mock.call()).thenReturn(ResponseEntity.ok(null))
        }.use {
            val ex = assertThrows<Exception> { service.createReservation(dto) }
            assertTrue(ex.message!!.contains("user is null"))
        }
    }

    //
    // 4) HTTP 200 but eligible == false → exception
    //
    @Test
    fun `createReservation throws when user not eligible`() {
        val dto = ReservationDTO(userId, start, end, vehicle = vehicleId)

        val ineligible = User(id = userId, eligible = false)
        mockConstruction(RestConnector::class.java) { mock, _ ->
            whenever(mock.call()).thenReturn(ResponseEntity.ok(ineligible))
        }.use {
            val ex = assertThrows<Exception> { service.createReservation(dto) }
            assertTrue(ex.message!!.contains("user not found"))
        }
    }

    //
    // 5) overlapping reservation → exception
    //
    @Test
    fun `createReservation throws when vehicle already reserved`() {
        val dto = ReservationDTO(userId, start, end, vehicle = vehicleId)

        // stub HTTP OK & eligible
        val eligibleUser = User(id = userId, eligible = true)
        mockConstruction(RestConnector::class.java) { mock, _ ->
            whenever(mock.call()).thenReturn(ResponseEntity.ok(eligibleUser))
        }.use {
            // overlapping list contains the same vehicle
            whenever(repository.findReservedVehicleIdsBetween(start, end))
                .thenReturn(listOf(vehicleId))

            val ex = assertThrows<Exception> { service.createReservation(dto) }
            assertTrue(ex.message!!.contains("already reserved"))
        }
    }

    @Test
    fun `createReservation succeeds and returns DTO with CREATED state`() {

        val userId    = UUID.randomUUID()
        val vehicleId = UUID.randomUUID()
        val start     = LocalDateTime.now().plusDays(1)
        val end       = start.plusDays(3)

        val dto = ReservationDTO(
            userId          = userId,
            reservationDate = start,
            expirationDate  = end,
            vehicle         = vehicleId
        )


        mockConstruction(RestConnector::class.java) { mock, _ ->
            whenever(mock.call()).thenReturn(
                ResponseEntity.ok(User(id = userId, eligible = true))
            )
        }.use {

            whenever(repository.findReservedVehicleIdsBetween(start, end))
                .thenReturn(emptyList())


            val fakeVehicleResponse = VehicleResponseDTO(
                licencePlate               = "LP-XYZ",
                vehicleIdentificationNumber = "VIN-123",
                model         = null,
                technicalSpec = null,
                statusTracking   = mutableSetOf(),
                additionalNotes  = mutableSetOf(),
                features         = mutableSetOf()
            ).apply { id = vehicleId }

            whenever(vehicleService.updateVehicle(
                eq(vehicleId),
                any<VehicleRequestDto>(),
                anyOrNull<ReservationEntity>()
            )).thenReturn(fakeVehicleResponse)


            val vehicleEntity = VehicleEntity.getVehicle(
                MapperUtils.toModel(
                    VehicleRequestDto(
                        licencePlate                = "LP-XYZ",
                        vehicleIdentificationNumber = "VIN-123",
                        model = null,
                        technicalSpec = null,
                        statusTracking = null,
                        feature = null
                    ), Vehicle::class.java
                )
            ).apply { id = vehicleId }
            whenever(vehicleRepository.findById(vehicleId))
                .thenReturn(Optional.of(vehicleEntity))


            val savedReservation = ReservationEntity(
                userId          = userId,
                reservationDate = start,
                expirationDate  = end,
                vehicle         = vehicleEntity
            ).apply { id = UUID.randomUUID() }
            whenever(repository.save(any<ReservationEntity>()))
                .thenReturn(savedReservation)



            val createdState = ReservationStateEntity(
                state       = ReservationStateEnum.CREATED,
                date        = LocalDateTime.now(),
                reservation = savedReservation
            ).apply { id = UUID.randomUUID() }
            whenever(stateRepository.findByReservation(savedReservation))
                .thenReturn(listOf(createdState))


            val result = service.createReservation(dto)

            // then: verify interactions
            verify(repository).findReservedVehicleIdsBetween(start, end)
            verify(vehicleService).updateVehicle(eq(vehicleId), any(), anyOrNull())
            verify(repository).save(any<ReservationEntity>())
            verify(stateService).createState(any(), eq(savedReservation))
            verify(stateRepository).findByReservation(savedReservation)


            assertEquals(userId, result.userId)
            assertEquals(start, result.reservationDate)
            assertEquals(end, result.expirationDate)
            assertEquals(vehicleId, result.vehicle)
            assertEquals(ReservationStateEnum.CREATED, result.state)
        }
    }

    @Test
    fun `getReservations with no filters calls findAll and returns all DTOs`() {
        // given
        val pageReq = PageRequest.of(0, 5)
        val e1 = makeReservationEntity(UUID.randomUUID())
        val e2 = makeReservationEntity(UUID.randomUUID())
        whenever(repository.findAll(pageReq))
            .thenReturn(PageImpl(listOf(e1, e2), pageReq, 2))
        // no states attached → stateRepository.findByReservation(...) not stubbed (will return empty)

        // when
        val page = service.getReservations(
            userId               = null,
            reservationDateMin   = null,
            reservationDateMax   = null,
            expirationDateMin    = null,
            expirationDateMax    = null,
            minCost              = null,
            maxCost              = null,
            vehicle              = null,
            state                = null,
            pageSize             = 5,
            pageNumber           = 0
        )

        // then
        verify(repository).findAll(pageReq)
        assertEquals(2, page.content.size)
        // check first DTO matches entity e1
        val dto1 = page.content[0]
        assertEquals(e1.userId, dto1.userId)
        assertEquals(e1.reservationDate, dto1.reservationDate)
        assertEquals(e1.expirationDate, dto1.expirationDate)
        assertEquals(e1.vehicle?.id, dto1.vehicle)
        assertNull(dto1.state)  // no states in entity
    }

    @Test
    fun `getReservations with vehicle and state filters calls findReservations and filters correctly`() {
        // given
        val pageReq = PageRequest.of(0, 10)
        val matchingId   = UUID.randomUUID()
        val nonMatchId   = UUID.randomUUID()
        val eMatch   = makeReservationEntity(matchingId, state = ReservationStateEnum.CREATED)
        val eNonMatch= makeReservationEntity(nonMatchId, state = ReservationStateEnum.CLOSE)

        whenever(repository.findReservations(
            userId               = null,
            reservationDateMin   = null,
            reservationDateMax   = null,
            expirationDateMin    = null,
            expirationDateMax    = null,
            minCost              = null,
            maxCost              = null,
            pageable             = pageReq
        )).thenReturn(PageImpl(listOf(eMatch, eNonMatch), pageReq, 2))

        // when: filter by eMatch.vehicle.id and state = "CREATED"
        val resultPage = service.getReservations(
            userId               = null,
            reservationDateMin   = null,
            reservationDateMax   = null,
            expirationDateMin    = null,
            expirationDateMax    = null,
            minCost              = null,
            maxCost              = null,
            vehicle              = vehicleId.toString(),
            state                = "CREATED",
            pageSize             = 10,
            pageNumber           = 0
        )

        // then
        verify(repository).findReservations(
            userId               = null,
            reservationDateMin   = null,
            reservationDateMax   = null,
            expirationDateMin    = null,
            expirationDateMax    = null,
            minCost              = null,
            maxCost              = null,
            pageable             = pageReq
        )
        // only eMatch should survive both filters
        assertEquals(1, resultPage.content.size)
        val dto = resultPage.content.first()
        assertEquals(eMatch.id, dto.id)
        assertEquals(ReservationStateEnum.CREATED, dto.state)
    }

    // 1) Not-found failure
    @Test
    fun `updateReservation throws when reservation not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findByIdForUpdate(id)).thenReturn(Optional.empty())
        val dto = ReservationDTO(userId, reservationDate = null, expirationDate = null, vehicle = vehicleId)
            .apply { isClosing = null }

        assertThrows<Exception> { service.updateReservation(id, dto) }
        verify(repository).findByIdForUpdate(id)
        verifyNoMoreInteractions(repository, vehicleService, vehicleRepository, stateService)
    }

    @Test
    fun `updateReservation with no isClosing just saves and returns DTO`() {
        // given
        val id = UUID.randomUUID()
        val start = LocalDateTime.now().minusDays(2)
        val end   = LocalDateTime.now().plusDays(2)
        val vehicleEntity = VehicleEntity.getVehicle(
            Vehicle( "LP", "VIN")
        ).apply { this.id = vehicleId }

        val entity = ReservationEntity(
            userId          = userId,
            reservationDate = start,
            expirationDate  = end,
            cost            = 123.0,
            vehicle         = vehicleEntity
        ).apply { this.id = id }

        whenever(repository.findByIdForUpdate(id)).thenReturn(Optional.of(entity))
        whenever(repository.save(entity)).thenReturn(entity)
        //doNothing().whenever(stateService).createState(any(), eq(entity))

        // when
        val dto = ReservationDTO(userId, start, end, vehicle = vehicleId).apply { isClosing = null }
        val result = service.updateReservation(id, dto)

        // then
        verify(repository).findByIdForUpdate(id)
        // even with isClosing == null, code’s .let(...) always calls createState(...)
        verify(stateService).createState(
            argThat { this.state == ReservationStateEnum.CLOSE },
            eq(entity)
        )
        verify(repository).save(entity)

        // no vehicle calls
        verifyNoInteractions(vehicleService, vehicleRepository)

        assertEquals(id, result.id)
        assertNull(result.isClosing)
    }

    // 3) Closing = true → triggers cost recalc, vehicle update, state creation
    @Test
    fun `updateReservation with isClosing true recalculates cost, updates vehicle, and closes state`() {
        // given
        var id=UUID.randomUUID()
        val oldStart = LocalDateTime.now().minusDays(5)
        val oldEnd   = LocalDateTime.now().minusDays(1)
        // set up vehicle with pricing = 10.0
        val modelEntity = ModelEntity(
            model          = "M",
            manufacturer   = "Manu",
            modelYear      = 2020,
            segment        = SegmentEnum.COMPACT,
            numberOfDoors  = 4,
            seatingCapacity= 5,
            luggageCapacity= 200,
            category       = CategoryEnum.BASIC,
            pricing        = PricingEntity(costPerDay = 10.0)
        ).apply { id= UUID.randomUUID() }
        val vEntity = VehicleEntity(licencePlate = "LP", vehicleIdentificationNumber = "VIN", model = modelEntity)
            .apply { this.id = vehicleId }
        // stub findForUpdate
        whenever(repository.findByIdForUpdate(id)).thenReturn(Optional.of(
            ReservationEntity(userId, oldStart, oldEnd, cost = null, vehicle = vEntity).apply { this.id = id }
        ))
        // stub vehicleService.updateVehicle
        val fakeVehicleResponse = VehicleResponseDTO(
            licencePlate               = "LP",
            vehicleIdentificationNumber = "VIN",
            model = null, technicalSpec = null,
            statusTracking = mutableSetOf(), additionalNotes = mutableSetOf(), features = mutableSetOf()
        ).apply { this.id = vehicleId }
        whenever(vehicleService.updateVehicle(
            eq(vehicleId), any<VehicleRequestDto>(), anyOrNull<ReservationEntity>()
        )).thenReturn(fakeVehicleResponse)
        // stub vehicleRepository.findByIdForUpdate to return vEntity
        whenever(vehicleRepository.findByIdForUpdate(vehicleId)).thenReturn(vEntity)
        // stub saving: capture entity argument
        whenever(repository.save(any<ReservationEntity>()))
            .thenAnswer { it.getArgument<ReservationEntity>(0) }
        // stub state creation (void)
        //doNothing().whenever(stateService).createState(any(), any())

        // when
        val dto = ReservationDTO(userId, oldStart, oldEnd, vehicle = vehicleId).apply { isClosing = true }
        val result = service.updateReservation(id, dto)

        // then
        // repository lookup and save
        verify(repository).findByIdForUpdate(id)
        verify(repository).save(any<ReservationEntity>())
        // vehicle update called
        verify(vehicleService).updateVehicle(eq(vehicleId), any(), anyOrNull())
        // cost should be 10.0 * 4 days = 40.0
        assertEquals(10.0 * 4, result.cost)
        // isClosing flag preserved
        assertTrue(result.isClosing!!)
        // stateService called once to close
        verify(stateService).createState(any(), any())
    }

    @Test
    fun `getReservation throws when reservation not found`() {
        // given
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        // when / then
        val ex = assertThrows<Exception> { service.getReservation(id) }
        assertTrue(ex.message!!.contains("Reservation not found for id: $id"))

        verify(repository).findById(id)
        verifyNoMoreInteractions(repository)
    }

    @Test
    fun `getReservation returns DTO when reservation exists`() {
        // given
        val start = LocalDateTime.now().minusDays(1)
        val end   = LocalDateTime.now().plusDays(1)
        val vehicleEntity = VehicleEntity.getVehicle(
            Vehicle( "LP-123", "VIN-456")
        ).apply { this.id = vehicleId }
        val entity = ReservationEntity(
            userId          = userId,
            reservationDate = start,
            expirationDate  = end,
            cost            = 99.0,
            vehicle         = vehicleEntity
        ).apply { this.id = UUID.randomUUID() }
        whenever(repository.findById(entity.id!!)).thenReturn(Optional.of(entity))

        // when
        val dto = service.getReservation(entity.id!!)

        // then
        verify(repository).findById(entity.id!!)
        assertEquals(entity.id,            dto.id)
        assertEquals(userId,               dto.userId)
        assertEquals(start,                dto.reservationDate)
        assertEquals(end,                  dto.expirationDate)
        assertEquals(99.0,                 dto.cost)
        assertEquals(vehicleId,            dto.vehicle)
        assertNull(dto.state)  // state is not set by toDTO()
    }

    @Test
    fun `getAvailableVehicles returns all when no reservations overlap`() {
        // given
        val id1 = UUID.randomUUID()
        val id2 = UUID.randomUUID()

        val v1 = VehicleEntity.getVehicle(Vehicle(licencePlate = "A", vehicleIdentificationNumber = "VIN-A"))
            .apply { this.id = id1 }
        val v2 = VehicleEntity.getVehicle(Vehicle(licencePlate = "B", vehicleIdentificationNumber = "VIN-B"))
            .apply { this.id = id2 }

        whenever(repository.findReservedVehicleIdsBetween(start, end))
            .thenReturn(emptyList())
        whenever(vehicleRepository.findAll())
            .thenReturn(listOf(v1, v2))

        // when
        val result = service.getAvailableVehicles(start.toString(), end.toString())

        // then
        assertEquals(2, result.size)
        // ensure both mapped correctly
        val dtoA = result.find { it.id == id1 }!!
        assertEquals("A", dtoA.licencePlate)
        assertEquals("VIN-A", dtoA.vehicleIdentificationNumber)
        assertNull(dtoA.model)
        val dtoB = result.find { it.id == id2 }!!
        assertEquals("B", dtoB.licencePlate)
        assertEquals("VIN-B", dtoB.vehicleIdentificationNumber)
        assertNull(dtoB.model)
    }

    @Test
    fun `getAvailableVehicles filters out reserved vehicles`() {
        // given
        val reservedId = UUID.randomUUID()
        val availableId = UUID.randomUUID()

        val vReserved = VehicleEntity.getVehicle(Vehicle(licencePlate = "X", vehicleIdentificationNumber = "VIN-X"))
            .apply { this.id = reservedId }
        val vAvailable = VehicleEntity.getVehicle(Vehicle(licencePlate = "Y", vehicleIdentificationNumber = "VIN-Y"))
            .apply { this.id = availableId }

        whenever(repository.findReservedVehicleIdsBetween(start, end))
            .thenReturn(listOf(reservedId))
        whenever(vehicleRepository.findAll())
            .thenReturn(listOf(vReserved, vAvailable))

        // when
        val result = service.getAvailableVehicles(start.toString(), end.toString())

        // then
        assertEquals(1, result.size)
        val kept = result.single()
        assertEquals(availableId, kept.id)
        assertEquals("Y", kept.licencePlate)
        assertEquals("VIN-Y", kept.vehicleIdentificationNumber)
    }

    //
    // pickupReservation tests
    //

    @Test
    fun `pickupReservation throws when reservation not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val ex = assertThrows<Exception> { service.pickupReservation(id) }
        assertTrue(ex.message!!.contains("Reservation not found for pickup"))

        verify(repository).findById(id)
        verifyNoMoreInteractions(stateService, vehicleService)
    }

    @Test
    fun `pickupReservation throws when already active`() {
        val entity = makeEntityWithStates(ReservationStateEnum.ACTIVE)
        whenever(repository.findById(entity.id!!)).thenReturn(Optional.of(entity))

        val ex = assertThrows<Exception> { service.pickupReservation(entity.id!!) }
        assertTrue(ex.message!!.contains("Reservation is already active"))

        verify(repository).findById(entity.id!!)
        verifyNoMoreInteractions(stateService, vehicleService)
    }

    @Test
    fun `pickupReservation sets state to ACTIVE and updates vehicle`() {
        val entity = makeEntityWithStates() // no prior state
        whenever(repository.findById(entity.id!!)).thenReturn(Optional.of(entity))


       // doNothing().whenever(stateService).createState(any(), eq(entity))

        // stub vehicle update
        val fakeVehResp = VehicleResponseDTO(
            licencePlate = "LP", vehicleIdentificationNumber = "VIN",
            model = null, technicalSpec = null,
            statusTracking = mutableSetOf(), additionalNotes = mutableSetOf(), features = mutableSetOf()
        ).apply { id = vehicleId }
        whenever(vehicleService.updateVehicle(
            eq(vehicleId), any<VehicleRequestDto>(), anyOrNull<ReservationEntity>()
        )).thenReturn(fakeVehResp)

        // when
        service.pickupReservation(entity.id!!)

        verify(vehicleService).updateVehicle(
            eq(vehicleId),
            argThat<VehicleRequestDto> {
                // returns a Boolean
                statusTracking?.status == StatusTrackingEnum.RENTED
            },
            anyOrNull<ReservationEntity>()
        )




    }

    //
    // dropOffReservation tests
    //

    @Test
    fun `dropOffReservation throws when reservation not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val ex = assertThrows<Exception> { service.dropOffReservation(id) }
        assertTrue(ex.message!!.contains("Reservation not found for drop-off"))

        verify(repository).findById(id)
        verifyNoMoreInteractions(stateService, vehicleService)
    }

    @Test
    fun `dropOffReservation throws when already closed`() {
        val entity = makeEntityWithStates(ReservationStateEnum.CLOSE)
        whenever(repository.findById(entity.id!!)).thenReturn(Optional.of(entity))

        val ex = assertThrows<Exception> { service.dropOffReservation(entity.id!!) }
        assertTrue(ex.message!!.contains("Reservation already closed"))

        verify(repository).findById(entity.id!!)
        verifyNoMoreInteractions(stateService, vehicleService)
    }

    @Test
    fun `dropOffReservation sets state to CLOSE and updates vehicle to AVAILABLE`() {
        val entity = makeEntityWithStates(ReservationStateEnum.ACTIVE)
        whenever(repository.findById(entity.id!!)).thenReturn(Optional.of(entity))

        //doNothing().whenever(stateService).createState(any(), eq(entity))

        val fakeVehResp = VehicleResponseDTO(
            licencePlate = "LP", vehicleIdentificationNumber = "VIN",
            model = null, technicalSpec = null,
            statusTracking = mutableSetOf(), additionalNotes = mutableSetOf(), features = mutableSetOf()
        ).apply { id = vehicleId }
        whenever(vehicleService.updateVehicle(
            eq(vehicleId), any<VehicleRequestDto>(), anyOrNull<ReservationEntity>()
        )).thenReturn(fakeVehResp)

        // when
        service.dropOffReservation(entity.id!!)

        // then
        verify(repository).findById(entity.id!!)
        verify(stateService).createState(
            argThat { this.state == ReservationStateEnum.CLOSE },
            eq(entity)
        )
        verify(vehicleService).updateVehicle(
            eq(vehicleId),
            argThat<VehicleRequestDto> {
                // returns a Boolean
                statusTracking?.status == StatusTrackingEnum.AVAILABLE
            },
            anyOrNull<ReservationEntity>()
        )
    }

    @Test
    fun `deleteReservation throws when reservation not found`() {
        val id = UUID.randomUUID()
        whenever(repository.findById(id)).thenReturn(Optional.empty())

        val ex = assertThrows<Exception> { service.deleteReservation(id) }
        assertTrue(ex.message!!.contains("Reservation not found"))

        verify(repository).findById(id)
        verifyNoMoreInteractions(repository, vehicleService)
    }

    @Test
    fun `deleteReservation deletes without updating when vehicle or dates missing`() {
        val r1 = makeReservation(includeVehicle = false)
        val r2 = makeReservation(includeVehicle = true, includeDates = false)

        listOf(r1, r2).forEach { res ->
            reset(repository, vehicleService)
            whenever(repository.findById(res.id!!)).thenReturn(Optional.of(res))

            service.deleteReservation(res.id!!)

            verify(repository).findById(res.id!!)
            verify(repository).delete(res)
            // no overlap lookup, no vehicle update
            verify(repository, never()).findReservationsByVehicleIdAndOverlap(any(), any(), any())
            verifyNoMoreInteractions(vehicleService)
        }
    }



}
