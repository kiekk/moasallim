package com.moasallim.api.application.unitprice.response

import com.moasallim.api.domain.unitprice.UnitPrice
import java.math.BigDecimal

data class UnitPriceResponse(
    val id: Long,
    val type: String,
    val typeLabel: String,
    val pricePerUnit: BigDecimal,
    val unit: String,
    val notes: String?,
) {
    companion object {
        fun from(unitPrice: UnitPrice): UnitPriceResponse {
            return UnitPriceResponse(
                id = unitPrice.id!!,
                type = unitPrice.type.name,
                typeLabel = unitPrice.type.label,
                pricePerUnit = unitPrice.pricePerUnit,
                unit = unitPrice.unit,
                notes = unitPrice.notes,
            )
        }
    }
}
