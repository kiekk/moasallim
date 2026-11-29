package com.moasallim.api.domain.spendingoal

interface SpendingGoalRepository {
    fun findById(id: Long): SpendingGoal?
    fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<SpendingGoal>
    fun save(spendingGoal: SpendingGoal): SpendingGoal
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
