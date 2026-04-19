package org.g19.lab04.payments.dtos

import java.util.*

data class CreateOrderResponseDTO(
  val id: UUID,
  val approvalLink: String
)