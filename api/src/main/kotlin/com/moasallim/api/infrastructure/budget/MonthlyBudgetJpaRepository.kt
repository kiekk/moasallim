package com.moasallim.api.infrastructure.budget

import com.moasallim.api.domain.budget.MonthlyBudget
import org.springframework.data.jpa.repository.JpaRepository

interface MonthlyBudgetJpaRepository : JpaRepository<MonthlyBudget, Long> {
    fun findByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): MonthlyBudget?
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MonthlyBudget>
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
