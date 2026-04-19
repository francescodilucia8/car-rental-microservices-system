package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.clients.CreatePaymentOrderResponse
import org.g19.lab04.reservation.clients.PaymentClient
import org.g19.lab04.reservation.dtos.*
import org.g19.lab04.reservation.dtos.utils.VehicleIdDTO
import org.g19.lab04.reservation.entities.ReservationEntity
import org.g19.lab04.reservation.exceptions.InvalidReservationException
import org.g19.lab04.reservation.exceptions.ReservationNotFoundException
import org.g19.lab04.reservation.models.User
import org.g19.lab04.reservation.models.utils.ReservationStateEnum
import org.g19.lab04.reservation.models.utils.ReservationStateEnum.*
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum
import org.g19.lab04.reservation.models.utils.StatusTrackingEnum.*
import org.g19.lab04.reservation.repositories.ReservationRepository
import org.g19.lab04.reservation.repositories.ReservationStateRepository
import org.g19.lab04.reservation.repositories.VehicleRepository
import org.g19.lab04.reservation.utils.RestConnector
import org.g19.lab04.reservation.utils.RestParams
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.util.MultiValueMap
import java.time.LocalDateTime
import java.util.*

@Service
class ReservationServiceImpl(
    @Autowired
    private val repository: ReservationRepository,
    @Autowired
    private val stateService: ReservationStateService,
    @Autowired
    private val stateRepository: ReservationStateRepository,
    @Autowired
    private val vehicleService: VehicleService,
    @Autowired
    private val vehicleRepository: VehicleRepository,
    private val reservationRepository: ReservationRepository,
    @Autowired
    private val paymentClient: PaymentClient,

    ) : ReservationService {

    @Transactional
    override fun createReservation(dto: ReservationDTO): ReservationDTO {
        val restParams = RestParams(
            baseUrl = "http://localhost:8084",
            path = "/api/v1/users/${dto.userId ?: throw Exception("user id is null")}",
            method = HttpMethod.GET,
            queryParams = MultiValueMap.fromSingleValue(mapOf("isEligible" to "true"))
        )

        val startDate = dto.reservationDate ?: throw InvalidReservationException("Start date is null")
        val endDate = dto.expirationDate ?: throw InvalidReservationException("End date is null")

        val overlappingReservations = repository.findReservedVehicleIdsBetween(
            startDate = startDate
        )

        if (overlappingReservations.any { it == dto.vehicle }) {
            throw Exception("Vehicle is already reserved in the selected date range")
        }

        vehicleService.updateVehicle(
            id = dto.vehicle ?: throw InvalidReservationException("vehicle id is null"),
            dto = VehicleRequestDto(
                statusTracking = StatusTrackingDTO(
                    status = StatusTrackingEnum.RENTED,
                    date = LocalDateTime.now()
                )
            )
        )

        val vehicle = vehicleRepository
            .findById(dto.vehicle ?: throw InvalidReservationException("vehicle id is null"))
            .orElseThrow { throw Exception("vehicle not found for id : ${dto.vehicle}") }

        val reservation = repository.save(
            ReservationEntity(
                userId = dto.userId,
                reservationDate = startDate,
                expirationDate = endDate,
                vehicle = vehicle,
                cost = dto.cost
            )
        )

        stateService.createState(
            dto = ReservationStateDTO(
                state = ReservationStateEnum.CREATED
            ),
            reservation = reservation
        )
        return reservation
            .toDTO().also {
                it.state = stateRepository.findByReservation(reservation)
                    .takeIf { state -> state.isNotEmpty() }
                    ?.maxBy { state -> state.date }
                    ?.state
                it.vehicle = dto.vehicle
            }
    }

    override fun getReservations(
        userId: String?,
        reservationDateMin: String?,
        reservationDateMax: String?,
        expirationDateMin: String?,
        expirationDateMax: String?,
        minCost: Double?,
        maxCost: Double?,
        vehicle: String?,
        state: String?,
        pageSize: Int,
        pageNumber: Int
    ): Page<ReservationDTO> {
        val page = PageRequest.of(pageNumber, pageSize)
        val reservations = if (
            userId == null &&
            reservationDateMax == null &&
            reservationDateMin == null &&
            expirationDateMin == null &&
            expirationDateMax == null &&
            minCost == null &&
            maxCost == null &&
            vehicle == null &&
            state == null
        ) {
            repository.findAll(page)
        } else {
            repository
                .findReservations(
                    userId = userId?.let { UUID.fromString(it) },
                    reservationDateMin = reservationDateMin?.let { LocalDateTime.parse(it) },
                    reservationDateMax = reservationDateMax?.let { LocalDateTime.parse(it) },
                    expirationDateMin = expirationDateMin?.let { LocalDateTime.parse(it) },
                    expirationDateMax = expirationDateMax?.let { LocalDateTime.parse(it) },
                    minCost = minCost,
                    maxCost = maxCost,
                    pageable = page
                )
        }.content
            .filter {
                vehicle?.let { vehicle ->
                    UUID.fromString(vehicle) == it.vehicle?.id
                } ?: true
            }
            .filter {
                state?.let { value ->
                    it.states
                        .takeIf { states -> states.isNotEmpty() }
                        ?.maxBy { state -> state.date }
                        ?.state
                        ?.equals(ReservationStateEnum.valueOf(value))
                } ?: true
            }.map { entity ->
                entity.toDTO().also {
                    it.state = stateRepository.findByReservation(entity)
                        .takeIf { s -> s.isNotEmpty() }
                        ?.maxBy { s -> s.date }
                        ?.state
                }
            }
//.map { it.toDTO() }
        return PageImpl(
            reservations,
            page,
            reservations.size.toLong()
        )
    }

    @Transactional
    override fun updateReservation(id: UUID, dto: ReservationDTO): ReservationDTO {
        val entity = repository
            .findByIdForUpdate(id)
            .orElseThrow { throw Exception("reservation not found for id : $id") }

        val isClosing = dto.isClosing

        if (isClosing != null && isClosing) {
            val duration = (entity.reservationDate ?: throw Exception("reservation date should not be null"))
                .until(
                    entity.expirationDate ?: LocalDateTime.now(),
                    java.time.temporal.ChronoUnit.DAYS
                )
            entity.expirationDate = LocalDateTime.now()
            vehicleService
                .updateVehicle(
                    id = dto.vehicle ?: throw Exception("vehicle id is null"),
                    dto = VehicleRequestDto(
                        statusTracking = StatusTrackingDTO(
                            status = AVAILABLE,
                            date = LocalDateTime.now()
                        )
                    )
                )
            entity.cost = dto.vehicle
                ?.let {
                    ((vehicleRepository.findByIdForUpdate(it) ?: throw Exception(" no vehicle found for id : $it"))
                        .model
                        ?.pricing
                        ?.costPerDay
                        ?: throw Exception("pricing should not be null")) * if (duration > 0) duration else throw Exception("duration should be greater than 0")

                }
        }

        entity
            .states
            .takeIf { it.isNotEmpty() }
            ?.maxBy { it.date }
            ?.takeIf { it.state == ACTIVE && dto.isClosing != null && dto.isClosing!! }
            .let {
                stateService
                    .createState(
                        dto = ReservationStateDTO(
                            state = ReservationStateEnum.CLOSE
                        ),
                        reservation = entity
                    )
            }

        return repository.save(entity).toDTO().also {
            it.vehicle = dto.vehicle
            it.isClosing = dto.isClosing
        }
    }

    override fun getReservation(id: UUID): ReservationDTO {
        return repository.findById(id).orElseThrow { throw ReservationNotFoundException(id.toString()) }
            .toDTO()
    }

    override fun getAvailableVehicles(start: String, end: String): List<VehicleResponseDTO> {
        val startDate = LocalDateTime.parse(start)
        val endDate = LocalDateTime.parse(end)

        val reservedVehicleIds = reservationRepository.findReservedVehicleIdsBetween(startDate)

        return vehicleRepository.findAll()
            .filter { vehicle -> vehicle.id !in reservedVehicleIds }
            .map { vehicle ->
                VehicleResponseDTO(
                    licencePlate = vehicle.licencePlate,
                    vehicleIdentificationNumber = vehicle.vehicleIdentificationNumber,
                    model = vehicle.model?.let { model ->
                        ModelDTO(
                            model = model.model,
                            manufacturer = model.manufacturer,
                            modelYear = model.modelYear,
                            segment = model.segment,
                            numberOfDoors = model.numberOfDoors,
                            seatingCapacity = model.seatingCapacity,
                            luggageCapacity = model.luggageCapacity,
                            category = model.category,
                            pricing = model.pricing?.let { pricing ->
                                PricingDTO(
                                    costPerDay = pricing.costPerDay,
                                    model = null
                                ).apply { id = pricing.id }
                            },
                            vehicle = mutableSetOf()
                        ).apply { id = model.id }
                    },
                    technicalSpec = vehicle.technicalSpec?.let { spec ->
                        TechnicalSpecDTO(
                            motorDisplacement = spec.motorDisplacement,
                            driveTrain = spec.driveTrain,
                            engineType = spec.engineType,
                            transmission = spec.transmission,
                            vehicle = VehicleIdDTO(vehicle.id.toString()),
                        ).apply { id = spec.id }
                    },
                    statusTracking = vehicle.statusTracking.map { st ->
                        StatusTrackingDTO(
                            status = st.status,
                            date = st.date,
                            kilometersTravelled = st.kilometersTravelled
                        ).apply { id = st.id }
                    }.toMutableSet(),
                    additionalNotes = vehicle.additionalNotes.map { note ->
                        AdditionalNoteDTO(
                            date = note.date,
                            note = note.note,
                            vehicle = vehicle.id
                        ).apply { id = note.id }
                    }.toMutableSet(),
                    features = vehicle.features.map { f ->
                        FeatureDTO(
                            name = f.name,
                            vehicle = vehicle.id
                        ).apply { id = f.id }
                    }.toMutableSet()
                ).apply {
                    id = vehicle.id
                }
            }
    }

    @Transactional
    override fun pickupReservation(id: UUID) {
        val reservation = repository.findById(id)
            .orElseThrow { Exception("Reservation not found for pickup") }

        val latestState = reservation.states.maxByOrNull { it.date }?.state
        if (latestState != null && latestState == ACTIVE) {
            throw Exception("Reservation is already active")
        }

        stateService.createState(
            dto = ReservationStateDTO(
                state = ACTIVE
            ),
            reservation = reservation
        )

        reservation.vehicle?.id?.let { vehicleId ->
            vehicleService.updateVehicle(
                id = vehicleId,
                dto = VehicleRequestDto(
                    statusTracking = StatusTrackingDTO(
                        status = StatusTrackingEnum.RENTED,
                        date = LocalDateTime.now()
                    )
                )
            )
        }
    }

    @Transactional
    override fun dropOffReservation(id: UUID){
        val reservation = repository.findById(id)
            .orElseThrow { Exception("Reservation not found for drop-off") }

        val latestState = reservation.states.maxByOrNull { it.date }?.state
        if (latestState != null && latestState == CLOSE) {
            throw Exception("Reservation already closed")
        }

        if( latestState != null && latestState != ACTIVE) {
            throw Exception("Cannot close a reservation that is not active")
        }

        val duration = (reservation.reservationDate ?: throw Exception("reservation date should not be null"))
            .until(
                reservation.expirationDate ?: LocalDateTime.now(),
                java.time.temporal.ChronoUnit.DAYS
            )

        reservation.cost = (reservation.vehicle
            ?.model
            ?.pricing
            ?.costPerDay
            ?: throw Exception("pricing should not be null")) * if (duration > 0) duration else throw Exception("duration should be greater than 0")


        stateService.createState(
            dto = ReservationStateDTO(
                state = CLOSE
            ),
            reservation = reservation
        )

        reservation.vehicle?.id?.let { vehicleId ->
            vehicleService.updateVehicle(
                id = vehicleId,
                dto = VehicleRequestDto(
                    statusTracking = StatusTrackingDTO(
                        status = AVAILABLE,
                        date = LocalDateTime.now()
                    )
                )
            )
        }

        repository.save(reservation)
    }


    @Transactional
    override fun deleteReservation(id: UUID) {
        val reservation = repository.findById(id)
            .orElseThrow { ReservationNotFoundException(id.toString()) }

        val vehicle = reservation.vehicle
        val vehicleId = vehicle?.id
        val deletedStart = reservation.reservationDate
        val deletedEnd = reservation.expirationDate

        repository.delete(reservation)

        if (vehicleId != null && deletedStart != null && deletedEnd != null) {
            val overlapping = repository.findReservationsByVehicleIdAndOverlap(
                vehicleId,
                deletedStart,
                deletedEnd
            )

            if (overlapping.isEmpty()) {
                try {
                    vehicleService.updateVehicle(
                        id = vehicleId,
                        dto = VehicleRequestDto(
                            statusTracking = StatusTrackingDTO(
                                status = StatusTrackingEnum.AVAILABLE,
                                date = LocalDateTime.now()
                            )
                        )
                    )
                } catch (e: Exception) {
                    println("Failed to update vehicle status: ${e.message}")
                }
            }
        }
    }

    override fun generatePaymentOrder(id: UUID): CreatePaymentOrderResponse {
        val reservation = repository.findById(id)
            .orElseThrow { ReservationNotFoundException(id.toString()) }

        val duration = (reservation.reservationDate ?: throw Exception("reservation date should not be null"))
            .until(
                reservation.expirationDate ?: LocalDateTime.now(),
                java.time.temporal.ChronoUnit.DAYS
            )

        if (duration <= 0) {
            throw IllegalStateException("Invalid reservation duration")
        }

        val costPerDay = reservation.vehicle?.model?.pricing?.costPerDay
            ?: throw IllegalStateException("Missing pricing")

        val totalCost = costPerDay * duration
        reservation.cost = totalCost
        repository.save(reservation)

        return paymentClient.createOrder(
            reservationId = reservation.id!!,
            amount = totalCost,
            currency = "EUR"
        )
    }


    @Transactional
    override fun capturePayment(orderId: UUID, token: String, payerId: String) {
        // Chiama il PaymentClient che inoltra verso il PaymentService
        paymentClient.captureOrder(orderId, token, payerId)
    }


}