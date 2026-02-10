package com.moasallim.api.infrastructure.budget

import com.moasallim.api.domain.budget.MonthlyBudget
import com.moasallim.api.domain.budget.MonthlyBudgetRepository
import org.springframework.stereotype.Repository

@Repository
class MonthlyBudgetRepositoryImpl(
    private val monthlyBudgetJpaRepository: MonthlyBudgetJpaRepository,
) : MonthlyBudgetRepository {

    override fun findByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): MonthlyBudget? {
        return monthlyBudgetJpaRepository.findByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    override fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MonthlyBudget> {
        return monthlyBudgetJpaRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    override fun save(monthlyBudget: MonthlyBudget): MonthlyBudget {
        return monthlyBudgetJpaRepository.save(monthlyBudget)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        monthlyBudgetJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
