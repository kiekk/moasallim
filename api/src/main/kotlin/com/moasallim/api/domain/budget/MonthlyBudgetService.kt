package com.moasallim.api.domain.budget

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class MonthlyBudgetService(
    private val monthlyBudgetRepository: MonthlyBudgetRepository,
) {

    fun getByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): MonthlyBudget? {
        return monthlyBudgetRepository.findByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    fun getAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MonthlyBudget> {
        return monthlyBudgetRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        monthlyBudgetRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    @Transactional
    fun setMonthlyBudget(budgetBookId: Long, year: Int, month: Int, amount: Long): MonthlyBudget {
        val existing = monthlyBudgetRepository.findByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)

        return if (existing != null) {
            existing.updateAmount(amount)
            existing
        } else {
            val budget = MonthlyBudget.create(budgetBookId, year, month, amount)
            monthlyBudgetRepository.save(budget)
        }
    }
}
