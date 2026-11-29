package com.moasallim.api.domain.foodwaste

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@Service
@Transactional(readOnly = true)
class FoodWasteService(
    private val foodWasteRepository: FoodWasteRepository,
) {

    fun getById(id: Long): FoodWasteRecord {
        return foodWasteRepository.findById(id)
            ?: throw CoreException(ErrorType.FOOD_WASTE_NOT_FOUND)
    }

    fun getByBudgetBookIdAndMonth(budgetBookId: Long, year: Int, month: Int): List<FoodWasteRecord> {
        val yearMonth = YearMonth.of(year, month)
        val startDate = yearMonth.atDay(1)
        val endDate = yearMonth.atEndOfMonth()
        return foodWasteRepository.findAllByBudgetBookIdAndDateRange(budgetBookId, startDate, endDate)
    }

    fun getByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<FoodWasteRecord> {
        return foodWasteRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        recordDate: LocalDate,
        weight: BigDecimal,
        notes: String?,
    ): FoodWasteRecord {
        val record = FoodWasteRecord.create(
            budgetBookId = budgetBookId,
            recordDate = recordDate,
            weight = weight,
            notes = notes,
        )
        return foodWasteRepository.save(record)
    }

    @Transactional
    fun update(
        id: Long,
        recordDate: LocalDate,
        weight: BigDecimal,
        notes: String?,
    ): FoodWasteRecord {
        val record = getById(id)
        record.update(recordDate, weight, notes)
        return record
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        foodWasteRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        foodWasteRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
