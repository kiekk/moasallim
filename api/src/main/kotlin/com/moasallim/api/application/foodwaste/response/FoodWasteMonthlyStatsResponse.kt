package com.moasallim.api.application.foodwaste.response

import java.math.BigDecimal

data class FoodWasteMonthlyStatsResponse(
    val month: Int,
    val totalWeight: BigDecimal,
    val recordCount: Int,
)
