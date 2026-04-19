package org.g19.lab04.reservation.controllers

import org.g19.lab04.reservation.dtos.ModelDTO
import org.g19.lab04.reservation.models.utils.CategoryEnum
import org.g19.lab04.reservation.models.utils.SegmentEnum
import org.g19.lab04.reservation.services.ModelService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.ResponseEntity
import org.springframework.http.ResponseEntity.ok
import org.springframework.http.ResponseEntity.status
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.net.HttpURLConnection.HTTP_CREATED
import java.util.UUID


@RestController
@RequestMapping("/api/v1/models")
class ModelController(
    @Autowired
    val service: ModelService
) {

    @GetMapping
    //@PreAuthorize("permitAll()")
    fun getAllModels(
        @RequestParam brand: String?,
        @RequestParam model: String?,
        @RequestParam modelYear: Int?,
        @RequestParam fromYear: Int?,
        @RequestParam toYear: Int?,
        @RequestParam segment: SegmentEnum?,
        @RequestParam numberOfDoors: Int?,
        @RequestParam seatingCapacity: Int?,
        @RequestParam luggageCapacity: Int?,
        @RequestParam category: CategoryEnum?,
        @RequestParam costPerDay: Double?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
        @RequestParam(defaultValue = "modelYear") sortBy: String
    ): ResponseEntity<Page<ModelDTO>> {
        val pageable = PageRequest.of(page, size, Sort.by(sortBy))
        return ok(
            service.getModelsWithPagination(
                brand,
                model,
                modelYear,
                fromYear,
                toYear,
                segment,
                numberOfDoors,
                seatingCapacity,
                luggageCapacity,
                category,
                costPerDay,
                pageable
            )
        )
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER','FLEET_MANAGER','MANAGER')")
    fun getModel(@PathVariable id: UUID): ResponseEntity<ModelDTO> {
        return ok(
            service.getModel(
                id
            )
        )
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun createModel(@RequestBody dto: ModelDTO): ResponseEntity<ModelDTO> {
        val created = service.createModel(dto)
        return status(HTTP_CREATED)
            .header("Location", "/api/v1/models/${created.id}")
            .body(created)
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun updateModel(
        @PathVariable id: UUID,
        @RequestBody dto: ModelDTO
    ): ResponseEntity<ModelDTO> {
        return ok(
            service
                .updateModel(
                    id,
                    dto
                )
        )
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER','MANAGER')")
    fun deleteModel(@PathVariable id: UUID): ResponseEntity<Void> {
        service.deleteModel(
            id
        )
        return ResponseEntity.noContent().build()
    }
    
}