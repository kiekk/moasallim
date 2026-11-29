package com.moasallim.api.infrastructure.transaction

import com.moasallim.api.domain.transaction.Transaction
import com.moasallim.api.domain.transaction.TransactionRepository
import com.moasallim.api.domain.transaction.TransactionType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class TransactionRepositoryImpl(
    private val transactionJpaRepository: TransactionJpaRepository,
) : TransactionRepository {

    override fun findById(id: Long): Transaction? {
        return transactionJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long, pageable: Pageable): Page<Transaction> {
        return transactionJpaRepository.findAllByBudgetBookId(budgetBookId, pageable)
    }

    override fun findAllByBudgetBookIdAndFilters(
        budgetBookId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        type: TransactionType?,
        categoryId: Long?,
        memberId: Long?,
        pageable: Pageable,
    ): Page<Transaction> {
        return transactionJpaRepository.findAllByFilters(
            budgetBookId, startDate, endDate, type?.name, categoryId, memberId, pageable
        )
    }

    override fun findAllByBudgetBookIdAndDateRange(budgetBookId: Long, startDate: LocalDate, endDate: LocalDate): List<Transaction> {
        return transactionJpaRepository.findAllByBudgetBookIdAndTransactionDateBetween(budgetBookId, startDate, endDate)
    }

    override fun save(transaction: Transaction): Transaction {
        return transactionJpaRepository.save(transaction)
    }

    override fun deleteById(id: Long) {
        transactionJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        transactionJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    override fun sumAmountByBudgetBookIdAndTypeAndDateRange(
        budgetBookId: Long,
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Long {
        return transactionJpaRepository.sumAmountByBudgetBookIdAndTypeAndDateRange(budgetBookId, type, startDate, endDate)
    }

    override fun sumAmountByBudgetBookIdAndTypeAndCategoryAndDateRange(
        budgetBookId: Long,
        type: TransactionType,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Long {
        return transactionJpaRepository.sumAmountByBudgetBookIdAndTypeAndCategoryAndDateRange(budgetBookId, type, categoryId, startDate, endDate)
    }

    override fun reassignMember(fromMemberId: Long, toMemberId: Long) {
        transactionJpaRepository.reassignMember(fromMemberId, toMemberId)
    }
}
