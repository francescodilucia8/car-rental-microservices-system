package org.g19.lab04.payments.controllers

import org.g19.lab04.payments.dtos.OrderResponseDTO
import org.g19.lab04.payments.services.OrderService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@CrossOrigin(origins = ["*"])
@RestController
@RequestMapping("/api/v1/paypal")
class PayPalController(
    private val orderService: OrderService
) {

    @GetMapping("/return")
    fun handleReturn(
        @RequestParam("token") paypalOrderId: String,
        @RequestParam("PayerID") payerId: String
    ): ResponseEntity<OrderResponseDTO> {
        val dto = orderService.captureOrderByPaypalId(paypalOrderId, payerId)
        return ResponseEntity.ok(dto)
    }

    @GetMapping("/cancel")
    fun handleCancel(
        @RequestParam("token") paypalOrderId: String
    ): ResponseEntity<OrderResponseDTO> {
        val dto = orderService.voidOrderByPaypalId(paypalOrderId)
        return ResponseEntity.ok(dto)
    }
}