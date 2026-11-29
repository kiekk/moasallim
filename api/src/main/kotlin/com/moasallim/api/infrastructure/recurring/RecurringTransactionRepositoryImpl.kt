package com.moasallim.api.infrastructure.recurring

import com.moasallim.api.domain.recurring.RecurringTransaction
import com.moasallim.api.domain.recurring.RecurringTransactionRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class RecurringTransactionRepositoryImpl(
    private val recurringTransactionJpaRepository: RecurringTransactionJpaRepository,
) : RecurringTransactionRepository {

    override fun findById(id: Long): RecurringTransaction? {
        return recurringTransactionJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<RecurringTransaction> {
        return recurringTransactionJpaRepository.findAllByBudgetBookId(budgetBookId)
    }

    override fun findAllActiveByDayOfMonth(dayOfMonth: Int): List<RecurringTransaction> {
        return recurringTransactionJpaRepository.findAllByIsActiveTrueAndDayOfMonth(dayOfMonth)
    }

    override fun save(recurringTransaction: RecurringTransaction): RecurringTransaction {
        return recurringTransactionJpaRepository.save(recurringTransaction)
    }

    override fun deleteById(id: Long) {
        recurringTransactionJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        recurringTransactionJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    override fun reassignMember(fromMemberId: Long, toMemberId: Long) {
        recurringTransactionJpaRepository.reassignMember(fromMemberId, toMemberId)
    }
}
