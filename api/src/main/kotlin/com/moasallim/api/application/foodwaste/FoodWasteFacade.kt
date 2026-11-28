package com.moasallim.api.application.foodwaste

import com.moasallim.api.application.foodwaste.request.FoodWasteCreateRequest
import com.moasallim.api.application.foodwaste.request.FoodWasteUpdateRequest
import com.moasallim.api.application.foodwaste.response.FoodWasteMonthlyStatsResponse
import com.moasallim.api.application.foodwaste.response.FoodWasteResponse
import com.moasallim.api.application.foodwaste.response.FoodWasteStatsResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.foodwaste.FoodWasteService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.YearMonth

@Component
@Transactional(readOnly = true)
class FoodWasteFacade(
    private val foodWasteService: FoodWasteService,
    private val budgetBookService: BudgetBookService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: FoodWasteCreateRequest): FoodWasteResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val record = foodWasteService.create(
            budgetBookId = bookId,
            recordDate = request.recordDate,
            weight = request.weight,
            notes = request.notes,
        )
        return FoodWasteResponse.from(record)
    }

    fun getByMonth(bookId: Long, memberId: Long, year: Int, month: Int): List<FoodWasteResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val records = foodWasteService.getByBudgetBookIdAndMonth(bookId, year, month)
        return records.map { FoodWasteResponse.from(it) }
    }

    fun getStats(bookId: Long, memberId: Long, year: Int, month: Int): FoodWasteStatsResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val records = foodWasteService.getByBudgetBookIdAndMonth(bookId, year, month)
        val totalWeight = records.fold(BigDecimal.ZERO) { acc, r -> acc + r.weight }
        val recordCount = records.size
        val daysInMonth = YearMonth.of(year, month).lengthOfMonth()
        val dailyAverage = totalWeight.divide(BigDecimal(daysInMonth), 2, RoundingMode.HALF_UP)
        return FoodWasteStatsResponse(
            year = year,
            month = month,
            totalWeight = totalWeight,
            recordCount = recordCount,
            dailyAverage = dailyAverage,
        )
    }

    fun getYearlyStats(bookId: Long, memberId: Long, year: Int): List<FoodWasteMonthlyStatsResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val records = foodWasteService.getByBudgetBookIdAndYear(bookId, year)
        return records
            .groupBy { it.recordDate.monthValue }
            .map { (month, monthRecords) ->
                FoodWasteMonthlyStatsResponse(
                    month = month,
                    totalWeight = monthRecords.fold(BigDecimal.ZERO) { acc, r -> acc + r.weight },
                    recordCount = monthRecords.size,
                )
            }
            .sortedBy { it.month }
    }

    @Transactional
    fun update(bookId: Long, recordId: Long, memberId: Long, request: FoodWasteUpdateRequest): FoodWasteResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val record = foodWasteService.update(
            id = recordId,
            recordDate = request.recordDate,
            weight = request.weight,
            notes = request.notes,
        )
        return FoodWasteResponse.from(record)
    }

    @Transactional
    fun delete(bookId: Long, recordId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        foodWasteService.delete(recordId)
    }
}
