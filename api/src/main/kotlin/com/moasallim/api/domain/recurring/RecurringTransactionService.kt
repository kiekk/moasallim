package com.moasallim.api.domain.recurring

import com.moasallim.api.domain.transaction.PaymentType
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class RecurringTransactionService(
    private val recurringTransactionRepository: RecurringTransactionRepository,
) {

    fun getById(id: Long): RecurringTransaction {
        return recurringTransactionRepository.findById(id)
            ?: throw CoreException(ErrorType.RECURRING_TRANSACTION_NOT_FOUND)
    }

    fun getAllByBudgetBookId(budgetBookId: Long): List<RecurringTransaction> {
        return recurringTransactionRepository.findAllByBudgetBookId(budgetBookId)
    }

    fun getActiveByDayOfMonth(day: Int): List<RecurringTransaction> {
        return recurringTransactionRepository.findAllActiveByDayOfMonth(day)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
        dayOfMonth: Int,
    ): RecurringTransaction {
        val recurringTransaction = RecurringTransaction.create(
            budgetBookId = budgetBookId,
            categoryId = categoryId,
            memberId = memberId,
            type = type,
            amount = amount,
            description = description,
            paymentType = paymentType,
            paymentDetail = paymentDetail,
            accountNumber = accountNumber,
            dayOfMonth = dayOfMonth,
        )
        return recurringTransactionRepository.save(recurringTransaction)
    }

    @Transactional
    fun update(
        id: Long,
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
        dayOfMonth: Int,
    ): RecurringTransaction {
        val recurringTransaction = getById(id)
        recurringTransaction.update(
            categoryId = categoryId,
            memberId = memberId,
            type = type,
            amount = amount,
            description = description,
            paymentType = paymentType,
            paymentDetail = paymentDetail,
            accountNumber = accountNumber,
            dayOfMonth = dayOfMonth,
        )
        return recurringTransaction
    }

    @Transactional
    fun toggleActive(id: Long): RecurringTransaction {
        val recurringTransaction = getById(id)
        recurringTransaction.toggleActive()
        return recurringTransaction
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        recurringTransactionRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        recurringTransactionRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    /** 가계부 멤버(budget_book_members.id)가 쓴 기록의 작성자를 다른 멤버로 바꾼다. */
    @Transactional
    fun reassignMember(fromMemberId: Long, toMemberId: Long) {
        recurringTransactionRepository.reassignMember(fromMemberId, toMemberId)
    }
}
