package com.moasallim.api.infrastructure.spendingoal

import com.moasallim.api.domain.spendingoal.SpendingGoal
import org.springframework.data.jpa.repository.JpaRepository

interface SpendingGoalJpaRepository : JpaRepository<SpendingGoal, Long> {
    fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<SpendingGoal>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
