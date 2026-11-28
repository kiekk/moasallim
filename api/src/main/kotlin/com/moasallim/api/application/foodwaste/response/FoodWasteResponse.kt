package com.moasallim.api.application.foodwaste.response

import com.moasallim.api.domain.foodwaste.FoodWasteRecord
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class FoodWasteResponse(
    val id: Long,
    val budgetBookId: Long,
    val recordDate: LocalDate,
    val weight: BigDecimal,
    val notes: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(record: FoodWasteRecord): FoodWasteResponse {
            return FoodWasteResponse(
                id = record.id!!,
                budgetBookId = record.budgetBookId,
                recordDate = record.recordDate,
                weight = record.weight,
                notes = record.notes,
                createdAt = record.createdAt,
                updatedAt = record.updatedAt,
            )
        }
    }
}
