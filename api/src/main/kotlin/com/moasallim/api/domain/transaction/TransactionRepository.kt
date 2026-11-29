package com.moasallim.api.domain.transaction

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TransactionRepository {
    fun findById(id: Long): Transaction?
    fun findAllByBudgetBookId(budgetBookId: Long, pageable: Pageable): Page<Transaction>
    fun findAllByBudgetBookIdAndFilters(
        budgetBookId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        type: TransactionType?,
        categoryId: Long?,
        memberId: Long?,
        pageable: Pageable,
    ): Page<Transaction>
    fun findAllByBudgetBookIdAndDateRange(budgetBookId: Long, startDate: LocalDate, endDate: LocalDate): List<Transaction>
    fun save(transaction: Transaction): Transaction
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
    fun sumAmountByBudgetBookIdAndTypeAndDateRange(
        budgetBookId: Long,
        type: TransactionType,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Long

    fun sumAmountByBudgetBookIdAndTypeAndCategoryAndDateRange(
        budgetBookId: Long,
        type: TransactionType,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Long
    fun reassignMember(fromMemberId: Long, toMemberId: Long)
}
