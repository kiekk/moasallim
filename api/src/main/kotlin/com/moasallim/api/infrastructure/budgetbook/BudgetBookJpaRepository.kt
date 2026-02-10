package com.moasallim.api.infrastructure.budgetbook

import com.moasallim.api.domain.budgetbook.BudgetBook
import org.springframework.data.jpa.repository.JpaRepository

interface BudgetBookJpaRepository : JpaRepository<BudgetBook, Long> {
    fun findByInviteCode(inviteCode: String): BudgetBook?
}
