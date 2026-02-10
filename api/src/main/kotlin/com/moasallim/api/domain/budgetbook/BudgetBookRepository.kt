package com.moasallim.api.domain.budgetbook

interface BudgetBookRepository {
    fun findById(id: Long): BudgetBook?
    fun findByInviteCode(inviteCode: String): BudgetBook?
    fun save(budgetBook: BudgetBook): BudgetBook
    fun deleteById(id: Long)
}
