package com.moasallim.api.domain.transaction

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class TransactionService(
    private val transactionRepository: TransactionRepository,
) {

    fun getById(id: Long): Transaction {
        return transactionRepository.findById(id)
            ?: throw CoreException(ErrorType.TRANSACTION_NOT_FOUND)
    }

    fun getByBudgetBookIdWithFilters(
        budgetBookId: Long,
        startDate: LocalDate?,
        endDate: LocalDate?,
        type: TransactionType?,
        categoryId: Long?,
        memberId: Long?,
        pageable: Pageable,
    ): Page<Transaction> {
        return transactionRepository.findAllByBudgetBookIdAndFilters(
            budgetBookId, startDate, endDate, type, categoryId, memberId, pageable
        )
    }

    fun getByBudgetBookIdAndDateRange(budgetBookId: Long, startDate: LocalDate, endDate: LocalDate): List<Transaction> {
        return transactionRepository.findAllByBudgetBookIdAndDateRange(budgetBookId, startDate, endDate)
    }

    fun sumAmount(budgetBookId: Long, type: TransactionType, startDate: LocalDate, endDate: LocalDate): Long {
        return transactionRepository.sumAmountByBudgetBookIdAndTypeAndDateRange(budgetBookId, type, startDate, endDate)
    }

    fun sumAmountByCategory(budgetBookId: Long, type: TransactionType, categoryId: Long, startDate: LocalDate, endDate: LocalDate): Long {
        return transactionRepository.sumAmountByBudgetBookIdAndTypeAndCategoryAndDateRange(budgetBookId, type, categoryId, startDate, endDate)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        transactionDate: LocalDate,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
    ): Transaction {
        val transaction = Transaction.create(
            budgetBookId = budgetBookId,
            categoryId = categoryId,
            memberId = memberId,
            type = type,
            amount = amount,
            description = description,
            transactionDate = transactionDate,
            paymentType = paymentType,
            paymentDetail = paymentDetail,
            accountNumber = accountNumber,
        )
        return transactionRepository.save(transaction)
    }

    @Transactional
    fun update(
        id: Long,
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        transactionDate: LocalDate,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
    ): Transaction {
        val transaction = getById(id)
        transaction.update(categoryId, memberId, type, amount, description, transactionDate, paymentType, paymentDetail, accountNumber)
        return transaction
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        transactionRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        transactionRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    /** 가계부 멤버(budget_book_members.id)가 쓴 기록의 작성자를 다른 멤버로 바꾼다. */
    @Transactional
    fun reassignMember(fromMemberId: Long, toMemberId: Long) {
        transactionRepository.reassignMember(fromMemberId, toMemberId)
    }
}
