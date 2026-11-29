package com.moasallim.api.infrastructure.foodwaste

import com.moasallim.api.domain.foodwaste.FoodWasteRecord
import com.moasallim.api.domain.foodwaste.FoodWasteRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.Year

@Repository
class FoodWasteRepositoryImpl(
    private val foodWasteJpaRepository: FoodWasteJpaRepository,
) : FoodWasteRepository {

    override fun findById(id: Long): FoodWasteRecord? {
        return foodWasteJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookIdAndDateRange(
        budgetBookId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<FoodWasteRecord> {
        return foodWasteJpaRepository.findAllByBudgetBookIdAndRecordDateBetween(budgetBookId, startDate, endDate)
    }

    override fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<FoodWasteRecord> {
        val startDate = Year.of(year).atDay(1)
        val endDate = Year.of(year).atDay(Year.of(year).length())
        return foodWasteJpaRepository.findAllByBudgetBookIdAndRecordDateBetween(budgetBookId, startDate, endDate)
    }

    override fun save(record: FoodWasteRecord): FoodWasteRecord {
        return foodWasteJpaRepository.save(record)
    }

    override fun deleteById(id: Long) {
        foodWasteJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        foodWasteJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
