package com.moasallim.api.application.unitprice.response

import com.moasallim.api.domain.unitprice.UnitPriceType
import java.math.BigDecimal

data class CostCalculationResponse(
    val type: String,
    val typeLabel: String,
    val quantity: BigDecimal,
    val unit: String,
    val pricePerUnit: BigDecimal,
    val estimatedCost: BigDecimal,
)
