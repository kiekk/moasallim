package com.moasallim.api.infrastructure.spendingoal

import com.moasallim.api.domain.spendingoal.SpendingGoal
import com.moasallim.api.domain.spendingoal.SpendingGoalRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class SpendingGoalRepositoryImpl(
    private val spendingGoalJpaRepository: SpendingGoalJpaRepository,
) : SpendingGoalRepository {

    override fun findById(id: Long): SpendingGoal? {
        return spendingGoalJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<SpendingGoal> {
        return spendingGoalJpaRepository.findAllByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    override fun save(spendingGoal: SpendingGoal): SpendingGoal {
        return spendingGoalJpaRepository.save(spendingGoal)
    }

    override fun deleteById(id: Long) {
        spendingGoalJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        spendingGoalJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
