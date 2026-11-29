package com.moasallim.api.application.foodwaste.response

import java.math.BigDecimal

data class FoodWasteStatsResponse(
    val year: Int,
    val month: Int,
    val totalWeight: BigDecimal,
    val recordCount: Int,
    val dailyAverage: BigDecimal,
)
