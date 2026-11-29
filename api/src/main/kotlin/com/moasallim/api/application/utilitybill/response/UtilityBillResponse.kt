package com.moasallim.api.application.utilitybill.response

import com.moasallim.api.domain.utilitybill.UtilityBill
import java.time.LocalDateTime

data class UtilityBillResponse(
    val id: Long,
    val budgetBookId: Long,
    val year: Int,
    val month: Int,
    val type: String,
    val amount: Long,
    val notes: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(utilityBill: UtilityBill): UtilityBillResponse {
            return UtilityBillResponse(
                id = utilityBill.id!!,
                budgetBookId = utilityBill.budgetBookId,
                year = utilityBill.year,
                month = utilityBill.month,
                type = utilityBill.type.name,
                amount = utilityBill.amount,
                notes = utilityBill.notes,
                createdAt = utilityBill.createdAt,
                updatedAt = utilityBill.updatedAt,
            )
        }
    }
}
