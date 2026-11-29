package com.moasallim.api.application.foodwaste.request

import java.math.BigDecimal
import java.time.LocalDate

data class FoodWasteCreateRequest(
    val recordDate: LocalDate,
    val weight: BigDecimal,
    val notes: String? = null,
)
