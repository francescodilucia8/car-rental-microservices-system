package org.g19.lab04.payments.controllers

import org.g19.lab04.payments.dtos.CreateOrderDTO
import org.g19.lab04.payments.dtos.CreateOrderResponseDTO
import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.services.OrderService
import org.springframework.http.ResponseEntity
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.net.URI
import java.util.UUID

@CrossOrigin(origins = ["*"])
@RestController
@RequestMapping("/api/v1/orders")
class OrderController(
    private val orderService: OrderService
) {

    @PostMapping
    //@PreAuthorize("hasRole('CUSTOMER')")
    fun createOrder(
        @RequestHeader("Idempotency-Key") idempotencyKey: String,
        @RequestBody dto: CreateOrderDTO
    ): ResponseEntity<CreateOrderResponseDTO> {
        val enrichedDto = dto.copy(idempotencyKey = idempotencyKey)
        val created = orderService.createOrder(enrichedDto)
        val locationUri = URI.create("/api/v1/orders/${created.id}")
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .header("Location", locationUri.toString())
            .body(created)
    }

    @GetMapping
    fun getAllOrders(): ResponseEntity<List<OrderResponseDTO>> {
        val orders = orderService.getAllOrders()
        return ResponseEntity.ok(orders)
    }

    @GetMapping("/{id}")
    fun getOrder(@PathVariable id: UUID): ResponseEntity<OrderResponseDTO> {
        val order = orderService.getOrder(id)
        return ResponseEntity.ok(order)
    }

    @GetMapping("/{id}/capture")
    //@PreAuthorize("hasRole('CUSTOMER')")
    fun captureOrder(
        @PathVariable id: UUID,
        @RequestParam("token") token: String,
        @RequestParam("PayerID") payerId: String
    ): ResponseEntity<OrderResponseDTO> {
        val captured = orderService.captureOrder(id, token, payerId)
        return ResponseEntity.ok(captured)
    }

    @GetMapping("/{id}/cancel")
    ////@PreAuthorize("hasAnyRole('CUSTOMER','STAFF')")
    fun cancelOrder(
        @PathVariable id: UUID,
        @RequestParam("token") token: String
    ): ResponseEntity<Void> {
        orderService.cancelOrder(id, token)
        return ResponseEntity.noContent().build()
    }



}