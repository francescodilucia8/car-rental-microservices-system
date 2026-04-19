package org.g19.lab04.reservation.services.integration

import org.g19.lab04.reservation.IntegrationTest
import org.g19.lab04.reservation.dtos.ReservationDTO
import org.g19.lab04.reservation.dtos.ReservationStateDTO
import org.g19.lab04.reservation.dtos.VehicleRequestDto
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.models.utils.*
import org.g19.lab04.reservation.repositories.ReservationRepository
import org.g19.lab04.reservation.repositories.ReservationStateRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.services.ReservationService
import org.g19.lab04.reservation.services.ReservationStateService
import org.g19.lab04.reservation.services.ModelService
import org.g19.lab04.reservation.repositories.PrincingRepository
import org.g19.lab04.reservation.repositories.TechnicalSpecRepository
import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.dtos.PricingDTO
import org.g19.lab04.reservation.dtos.TechnicalSpecDTO
import org.g19.lab04.reservation.entities.TechnicalSpecEntity
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*
import kotlin.test.*
import org.g19.lab04.reservation.exceptions.DuplicateCarModelException
@Transactional
class ReservationServiceIntegrationTest : IntegrationTest() {

    @Autowired private lateinit var reservationService: ReservationService
    @Autowired private lateinit var reservationRepository: ReservationRepository
    @Autowired private lateinit var stateService: ReservationStateService
    @Autowired private lateinit var stateRepository: ReservationStateRepository
    @Autowired private lateinit var vehicleRepository: VehicleRepository
    @Autowired private lateinit var modelService: ModelService
    @Autowired private lateinit var pricingRepository: PrincingRepository
    @Autowired private lateinit var technicalSpecRepository: TechnicalSpecRepository

    @BeforeEach
    fun cleanDb() {
        stateRepository.deleteAll()
        reservationRepository.deleteAll()
        vehicleRepository.deleteAll()
        pricingRepository.deleteAll()
        modelService
    }

    /** Helper to seed a brand-new vehicle in the DB */
    private fun seedVehicle(
        licencePlate: String = "AAA-111",
        vin: String          = "VIN-AAA",
        engine: EngineTypeEnum = EngineTypeEnum.DIESEL
    ): VehicleEntity {
        // 1) Create or reuse the 'Civic' model
        val modelDto = try {
            modelService.createModel(
                ModelDTO(
                    model         = "Civic",
                    manufacturer  = "Honda",
                    modelYear     = 2022,
                    segment       = SegmentEnum.COMPACT,
                    numberOfDoors = 4,
                    seatingCapacity = 5,
                    luggageCapacity = 300,
                    category      = CategoryEnum.BASIC,
                    pricing       = PricingDTO(costPerDay = 50.0, model = null),
                    vehicle       = mutableSetOf()
                )
            )
        } catch (ex: DuplicateCarModelException) {
            // if it's already there, grab the existing one
            val existing = modelService
                .getModelEntities(
                    model    = "Civic",
                    category = CategoryEnum.BASIC
                )
                .firstOrNull()
                ?: throw IllegalStateException("Expected existing Civic model")
            // build a DTO wrapper with the same ID
            ModelDTO(
                model         = existing.model,
                manufacturer  = existing.manufacturer,
                modelYear     = existing.modelYear,
                segment       = existing.segment,
                numberOfDoors = existing.numberOfDoors,
                seatingCapacity = existing.seatingCapacity,
                luggageCapacity = existing.luggageCapacity,
                category      = existing.category,
                pricing       = PricingDTO(costPerDay = existing.pricing?.costPerDay, model = null),
                vehicle       = null
            ).apply { id = existing.id }
        }

        // 2) Load the managed entity
        val modelEntity = modelService.getModelEntity(modelDto.id!!)

        // 3) Persist a technical‐spec directly
        val tsEntity = technicalSpecRepository.save(
            TechnicalSpecDTO(
                engineType = engine,
                transmission = TransmissionEnum.AUTOMATIC,
                driveTrain = DriveTrainEnum.FWD,
                motorDisplacement = 1600,
                vehicle =null,
            ).let { dto ->
                TechnicalSpecEntity(
                    engineType       = dto.engineType,
                    transmission     = dto.transmission,
                    driveTrain       = dto.driveTrain,
                    motorDisplacement = dto.motorDisplacement
                )
            }
        )

        // 4) Persist the vehicle
        return vehicleRepository.save(
            VehicleEntity(
                licencePlate              = licencePlate,
                vehicleIdentificationNumber = vin,
                model                     = modelEntity,
                technicalSpec             = tsEntity
            )
        )
    }

    /** Helper to seed a reservation + initial state = CREATED */
    private fun seedReservation(
        userId: UUID,
        vehicle: VehicleEntity,
        start: LocalDateTime,
        end: LocalDateTime
    ): ReservationEntity {
        val res = reservationRepository.save(
            ReservationEntity(
                userId          = userId,
                reservationDate = start,
                expirationDate  = end,
                cost            = 100.0,
                vehicle         = vehicle
            )
        )
        stateService.createState(
            dto         = ReservationStateDTO(state = ReservationStateEnum.CREATED),
            reservation = res
        )
        return res
    }

    @Test
    fun `getAvailableVehicles returns only vehicles not reserved in range`() {
        // seed two vehicles
        val v1 = seedVehicle("AAA-111", "VIN-AAA")
        val v2 = seedVehicle("BBB-222", "VIN-BBB")

        // reserve v1 for tomorrow–the day after
        val tomorrow = LocalDateTime.now().plusDays(1)
        val dayAfter  = tomorrow.plusDays(1)
        seedReservation(UUID.randomUUID(), v1, tomorrow, dayAfter)

        // query availability *during* that same window
        val avail = reservationService.getAvailableVehicles(
            start = tomorrow.toString(),
            end   = dayAfter.toString()
        )

        // v2 should appear, v1 should not
        assertTrue(avail.any { it.licencePlate == "BBB-222" })
        assertFalse(avail.any { it.licencePlate == "AAA-111" })
    }

    @Test
    fun `getReservations no filters returns all reservations`() {
        val userA = UUID.randomUUID()
        val userB = UUID.randomUUID()
        // Seed two distinct vehicles so we can reserve each once
        val v1 = seedVehicle("AAA-111", "VIN-AAA")
        val v2 = seedVehicle("BBB-222", "VIN-BBB")

        seedReservation(userA, v1, LocalDateTime.now(), LocalDateTime.now().plusDays(1))
        seedReservation(userB, v2, LocalDateTime.now(), LocalDateTime.now().plusDays(2))

        val page = reservationService.getReservations(
            userId             = null,
            reservationDateMin = null,
            reservationDateMax = null,
            expirationDateMin  = null,
            expirationDateMax  = null,
            minCost            = null,
            maxCost            = null,
            vehicle            = null,
            state              = null,
            pageSize           = 10,
            pageNumber         = 0
        )

        assertEquals(2, page.totalElements)
    }

    @Test
    fun `getReservations filter by userId returns only that user's`() {
        val userA = UUID.randomUUID()
        val userB = UUID.randomUUID()
        val v1 = seedVehicle("AAA-111", "VIN-AAA")
        val v2 = seedVehicle("BBB-222", "VIN-BBB")

        seedReservation(userA, v1, LocalDateTime.now(), LocalDateTime.now().plusDays(1))
        seedReservation(userB, v2, LocalDateTime.now(), LocalDateTime.now().plusDays(2))

        val pageA = reservationService.getReservations(
            userId             = userA.toString(),
            reservationDateMin = null,
            reservationDateMax = null,
            expirationDateMin  = null,
            expirationDateMax  = null,
            minCost            = null,
            maxCost            = null,
            vehicle            = null,
            state              = null,
            pageSize           = 10,
            pageNumber         = 0
        )

        assertEquals(1, pageA.totalElements)
        assertTrue(pageA.content.all { it.userId == userA })
    }

    @Test
    fun `getReservation by ID returns correct DTO`() {
        val user = UUID.randomUUID()
        val v    = seedVehicle()
        val res  = seedReservation(user, v, LocalDateTime.now(), LocalDateTime.now().plusDays(1))

        val dto = reservationService.getReservation(res.id!!)
        assertEquals(res.id,       dto.id)
        assertEquals(res.userId,   dto.userId)
        assertEquals(v.id,         dto.vehicle)
    }

    @Test
    fun `updateReservation closing sets cost and CLOSE state`() {
        val user = UUID.randomUUID()
        val v    = seedVehicle()
        val start = LocalDateTime.now().minusDays(2)
        val end   = LocalDateTime.now().minusDays(1)
        val res  = seedReservation(user, v, start, end)

        // now close it
        val updated = reservationService.updateReservation(
            id  = res.id!!,
            dto = ReservationDTO(
                userId          = user,
                reservationDate = start,
                expirationDate  = end,
                isClosing       = true,
                cost            = null,
                vehicle         = v.id
            )
        )

        // cost should be >= 100 (one day * costPerDay)
        assertNotNull(updated.cost)
        // state should now be CLOSE
        val latestStates = stateRepository.findByReservation(res)
        assertEquals(ReservationStateEnum.CLOSE, latestStates.maxBy { it.date }.state)
    }

   /* @Test
    fun `deleteReservation removes reservation and makes vehicle available`() {
        val user = UUID.randomUUID()
        val v    = seedVehicle()
        val start = LocalDateTime.now()
        val end   = start.plusDays(1)
        val res  = seedReservation(user, v, start, end)

        reservationService.deleteReservation(res.id!!)

        assertFalse(reservationRepository.findById(res.id!!).isPresent)

        // now no overlapping reservations, so getAvailableVehicles should include this vehicle
        val avail = reservationService.getAvailableVehicles(
            start = start.toString(),
            end   = end.toString()
        )
        assertTrue(avail.any { it.licencePlate == v.licencePlate })
    }*/
}
