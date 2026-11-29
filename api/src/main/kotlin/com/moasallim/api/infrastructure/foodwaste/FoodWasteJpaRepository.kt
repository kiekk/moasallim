package com.moasallim.api.infrastructure.foodwaste

import com.moasallim.api.domain.foodwaste.FoodWasteRecord
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate

interface FoodWasteJpaRepository : JpaRepository<FoodWasteRecord, Long> {

    fun findAllByBudgetBookIdAndRecordDateBetween(
        budgetBookId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<FoodWasteRecord>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
