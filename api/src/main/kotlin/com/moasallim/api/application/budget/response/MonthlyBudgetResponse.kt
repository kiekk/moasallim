package com.moasallim.api.application.budget.response

import com.moasallim.api.domain.budget.MonthlyBudget

data class MonthlyBudgetResponse(
    val id: Long,
    val year: Int,
    val month: Int,
    val amount: Long,
) {
    companion object {
        fun from(budget: MonthlyBudget): MonthlyBudgetResponse {
            return MonthlyBudgetResponse(
                id = budget.id!!,
                year = budget.year,
                month = budget.month,
                amount = budget.amount,
            )
        }
    }
}
