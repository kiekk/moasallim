package com.moasallim.api.domain.budget

interface MonthlyBudgetRepository {
    fun findByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): MonthlyBudget?
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MonthlyBudget>
    fun save(monthlyBudget: MonthlyBudget): MonthlyBudget
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
