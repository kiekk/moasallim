package com.moasallim.api.infrastructure.budgetbook

import com.moasallim.api.domain.budgetbook.BudgetBookMember
import com.moasallim.api.domain.budgetbook.BudgetBookMemberRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class BudgetBookMemberRepositoryImpl(
    private val budgetBookMemberJpaRepository: BudgetBookMemberJpaRepository,
) : BudgetBookMemberRepository {

    override fun findById(id: Long): BudgetBookMember? {
        return budgetBookMemberJpaRepository.findByIdOrNull(id)
    }

    override fun findByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): BudgetBookMember? {
        return budgetBookMemberJpaRepository.findByBudgetBookIdAndMemberId(budgetBookId, memberId)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<BudgetBookMember> {
        return budgetBookMemberJpaRepository.findAllByBudgetBookId(budgetBookId)
    }

    override fun findAllByMemberId(memberId: Long): List<BudgetBookMember> {
        return budgetBookMemberJpaRepository.findAllByMemberId(memberId)
    }

    override fun existsByBudgetBookIdAndMemberId(budgetBookId: Long, memberId: Long): Boolean {
        return budgetBookMemberJpaRepository.existsByBudgetBookIdAndMemberId(budgetBookId, memberId)
    }

    override fun save(budgetBookMember: BudgetBookMember): BudgetBookMember {
        return budgetBookMemberJpaRepository.save(budgetBookMember)
    }

    override fun deleteById(id: Long) {
        budgetBookMemberJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        budgetBookMemberJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
