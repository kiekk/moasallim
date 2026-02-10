package com.moasallim.api.domain.budgetbook

interface BudgetBookMemberRepository {
    fun findById(id: Long): BudgetBookMember?
    fun findByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): BudgetBookMember?
    fun findAllByBudgetBookId(budgetBookId: Long): List<BudgetBookMember>
    fun findAllByMemberId(memberId: Long): List<BudgetBookMember>
    fun existsByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): Boolean
    fun save(budgetBookMember: BudgetBookMember): BudgetBookMember
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
