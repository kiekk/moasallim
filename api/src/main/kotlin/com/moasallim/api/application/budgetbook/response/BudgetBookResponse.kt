package com.moasallim.api.application.budgetbook.response

import com.moasallim.api.domain.budgetbook.BudgetBook

data class BudgetBookResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val ownerId: Long,
    val inviteCode: String,
) {
    companion object {
        fun from(budgetBook: BudgetBook): BudgetBookResponse {
            return BudgetBookResponse(
                id = budgetBook.id!!,
                name = budgetBook.name,
                description = budgetBook.description,
                ownerId = budgetBook.ownerId,
                inviteCode = budgetBook.inviteCode,
            )
        }
    }
}
