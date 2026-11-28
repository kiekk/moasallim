package com.moasallim.api.application.unitprice.request

import com.moasallim.api.domain.unitprice.UnitPriceType
import java.math.BigDecimal

data class UnitPriceUpsertRequest(
    val type: UnitPriceType,
    val pricePerUnit: BigDecimal,
    val unit: String,
    val notes: String? = null,
)
