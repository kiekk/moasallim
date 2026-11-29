package com.moasallim.api.application.spendingoal.response

import com.moasallim.api.domain.spendingoal.SpendingGoal

data class SpendingGoalResponse(
    val id: Long,
    val name: String,
    val categoryId: Long?,
    val categoryName: String?,
    val year: Int,
    val month: Int,
    val targetAmount: Long,
    val currentAmount: Long,
    val achievementPercent: Int,
) {
    companion object {
        fun from(
            goal: SpendingGoal,
            currentAmount: Long,
            categoryName: String? = null,
        ): SpendingGoalResponse {
            val achievementPercent = if (goal.targetAmount > 0) {
                ((currentAmount.toDouble() / goal.targetAmount.toDouble()) * 100).toInt().coerceAtMost(100)
            } else {
                0
            }
            return SpendingGoalResponse(
                id = goal.id!!,
                name = goal.name,
                categoryId = goal.categoryId,
                categoryName = categoryName,
                year = goal.year,
                month = goal.month,
                targetAmount = goal.targetAmount,
                currentAmount = currentAmount,
                achievementPercent = achievementPercent,
            )
        }
    }
}
