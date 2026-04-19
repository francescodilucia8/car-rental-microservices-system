package org.g19.lab04.reservation.services

import org.g19.lab04.reservation.dtos.AdditionalNoteDTO
import org.g19.lab04.reservation.entities.AdditionalNoteEntity
import org.g19.lab04.reservation.entities.VehicleEntity
import org.g19.lab04.reservation.exceptions.InvalidAddNoteException
import org.g19.lab04.reservation.models.AdditionalNote
import org.g19.lab04.reservation.repositories.AdditionalNoteRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class AdditionalNoteServiceImpl(
    @Autowired
    private val repository: AdditionalNoteRepository
) : AdditionalNoteService {

    private val logger = LoggerFactory.getLogger(AdditionalNoteServiceImpl::class.java)

    override fun getAdditionalNote(id: UUID): AdditionalNoteDTO {
        return repository.findById(id).orElseThrow {
            logger.warn("Error getting additional note for id: $id")
            throw InvalidAddNoteException("invalid id for additional note, id: $id")
        }.let {
            AdditionalNoteDTO(
                note = it.note,
                date = it.date,
                vehicle = (it.vehicle ?: throw InvalidAddNoteException("vehicle should not be null")).id
            ).also { dto ->
                dto.id = it.id
            }
        }
    }

    override fun getAdditionalNotes(
        note: String?,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        vehicle: UUID?
    ): Collection<AdditionalNoteDTO> {
        logger.info("Getting additional notes for note: $note, fromDate: $fromDate, toDate: $toDate, vehicle: $vehicle")
        return if(
            note == null && fromDate == null && toDate == null && vehicle == null
        ){
            repository.findAll()
        }else{
            repository
                .findAdditionalNoteByNoteOrDate(
                    note = note,
                    fromDate = fromDate,
                    toDate = toDate,
                    vehicle = vehicle)
        }.map {
            AdditionalNoteDTO(
                note = it.note,
                date = it.date,
                vehicle = (it.vehicle ?: throw InvalidAddNoteException("vehicle should not be null")).id
            ).also { dto ->
                dto.id = it.id
            }
        }
    }

    @Transactional
    override fun addAdditionalNote(additionalNote: AdditionalNoteDTO, vehicle: VehicleEntity): AdditionalNoteDTO {
        val model = AdditionalNote(
            note = additionalNote.note,
            date = LocalDateTime.now()
        )
        val entity = AdditionalNoteEntity.getAdditionalNote(model, vehicle)
        val saved = repository.save(entity)
        logger.info("AdditionalNote created with id: ${saved.id}")
        return AdditionalNoteDTO(
            note = saved.note,
            date = saved.date,
            vehicle = (saved.vehicle ?: throw InvalidAddNoteException("vehicle should not be null")).id
        ).also { dto ->
            dto.id = saved.id
        }
    }

    @Transactional
    override fun updateAdditionalNote(id: UUID, additionalNote: AdditionalNoteDTO): AdditionalNoteDTO {
        val entity = repository.findById(id).orElseThrow { throw InvalidAddNoteException("invalid id for additional note, id: $id") }
        entity.note = additionalNote.note
        entity.date = LocalDateTime.now()
        val saved = repository.save(entity)
        logger.info("AdditionalNote updated with id: ${saved.id}")
        return AdditionalNoteDTO(
            note = saved.note,
            date = saved.date,
            vehicle = (saved.vehicle ?: throw InvalidAddNoteException("vehicle should not be null")).id
        ).also { dto ->
            dto.id = saved.id
        }
    }
}