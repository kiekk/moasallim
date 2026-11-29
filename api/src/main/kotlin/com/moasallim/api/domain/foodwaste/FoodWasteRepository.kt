package com.moasallim.api.domain.foodwaste

import java.time.LocalDate

interface FoodWasteRepository {
    fun findById(id: Long): FoodWasteRecord?
    fun findAllByBudgetBookIdAndDateRange(budgetBookId: Long, startDate: LocalDate, endDate: LocalDate): List<FoodWasteRecord>
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<FoodWasteRecord>
    fun save(record: FoodWasteRecord): FoodWasteRecord
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
