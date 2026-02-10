package com.moasallim.api.infrastructure.budgetbook

import com.moasallim.api.domain.budgetbook.BudgetBookMember
import org.springframework.data.jpa.repository.JpaRepository

interface BudgetBookMemberJpaRepository : JpaRepository<BudgetBookMember, Long> {
    fun findByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): BudgetBookMember?
    fun findAllByBudgetBookId(budgetBookId: Long): List<BudgetBookMember>
    fun findAllByMemberId(memberId: Long): List<BudgetBookMember>
    fun existsByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): Boolean
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
