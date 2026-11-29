package com.moasallim.api.domain.spendingoal

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class SpendingGoalService(
    private val spendingGoalRepository: SpendingGoalRepository,
) {

    fun getById(id: Long): SpendingGoal {
        return spendingGoalRepository.findById(id)
            ?: throw CoreException(ErrorType.SPENDING_GOAL_NOT_FOUND)
    }

    fun getAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<SpendingGoal> {
        return spendingGoalRepository.findAllByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        categoryId: Long?,
        year: Int,
        month: Int,
        targetAmount: Long,
        name: String,
    ): SpendingGoal {
        val goal = SpendingGoal.create(
            budgetBookId = budgetBookId,
            categoryId = categoryId,
            year = year,
            month = month,
            targetAmount = targetAmount,
            name = name,
        )
        return spendingGoalRepository.save(goal)
    }

    @Transactional
    fun update(id: Long, name: String, targetAmount: Long): SpendingGoal {
        val goal = getById(id)
        goal.update(name, targetAmount)
        return goal
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        spendingGoalRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        spendingGoalRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
