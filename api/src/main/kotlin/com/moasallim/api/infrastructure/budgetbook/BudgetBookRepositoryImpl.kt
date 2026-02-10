package com.moasallim.api.infrastructure.budgetbook

import com.moasallim.api.domain.budgetbook.BudgetBook
import com.moasallim.api.domain.budgetbook.BudgetBookRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class BudgetBookRepositoryImpl(
    private val budgetBookJpaRepository: BudgetBookJpaRepository,
) : BudgetBookRepository {

    override fun findById(id: Long): BudgetBook? {
        return budgetBookJpaRepository.findByIdOrNull(id)
    }

    override fun findByInviteCode(inviteCode: String): BudgetBook? {
        return budgetBookJpaRepository.findByInviteCode(inviteCode)
    }

    override fun save(budgetBook: BudgetBook): BudgetBook {
        return budgetBookJpaRepository.save(budgetBook)
    }

    override fun deleteById(id: Long) {
        budgetBookJpaRepository.deleteById(id)
    }
}
