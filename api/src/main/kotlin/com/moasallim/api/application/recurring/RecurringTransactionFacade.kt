package com.moasallim.api.application.recurring

import com.moasallim.api.application.recurring.request.RecurringTransactionCreateRequest
import com.moasallim.api.application.recurring.request.RecurringTransactionUpdateRequest
import com.moasallim.api.application.recurring.response.RecurringTransactionResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.recurring.RecurringTransactionService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class RecurringTransactionFacade(
    private val recurringTransactionService: RecurringTransactionService,
    private val budgetBookService: BudgetBookService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: RecurringTransactionCreateRequest): RecurringTransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        budgetBookService.validateBookMember(bookId, request.memberId)
        val recurringTransaction = recurringTransactionService.create(
            budgetBookId = bookId,
            categoryId = request.categoryId,
            memberId = request.memberId,
            type = request.type,
            amount = request.amount,
            description = request.description,
            paymentType = request.paymentType,
            paymentDetail = request.paymentDetail,
            accountNumber = request.accountNumber,
            dayOfMonth = request.dayOfMonth,
        )
        return RecurringTransactionResponse.from(recurringTransaction)
    }

    fun getAll(bookId: Long, memberId: Long): List<RecurringTransactionResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return recurringTransactionService.getAllByBudgetBookId(bookId)
            .map { RecurringTransactionResponse.from(it) }
    }

    @Transactional
    fun update(bookId: Long, id: Long, memberId: Long, request: RecurringTransactionUpdateRequest): RecurringTransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        budgetBookService.validateBookMember(bookId, request.memberId)
        val recurringTransaction = recurringTransactionService.update(
            id = id,
            categoryId = request.categoryId,
            memberId = request.memberId,
            type = request.type,
            amount = request.amount,
            description = request.description,
            paymentType = request.paymentType,
            paymentDetail = request.paymentDetail,
            accountNumber = request.accountNumber,
            dayOfMonth = request.dayOfMonth,
        )
        return RecurringTransactionResponse.from(recurringTransaction)
    }

    @Transactional
    fun toggleActive(bookId: Long, id: Long, memberId: Long): RecurringTransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val recurringTransaction = recurringTransactionService.toggleActive(id)
        return RecurringTransactionResponse.from(recurringTransaction)
    }

    @Transactional
    fun delete(bookId: Long, id: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        recurringTransactionService.delete(id)
    }
}
