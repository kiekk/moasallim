package com.moasallim.api.application.transaction

import com.moasallim.api.application.transaction.request.TransactionCreateRequest
import com.moasallim.api.application.transaction.request.TransactionUpdateRequest
import com.moasallim.api.application.transaction.response.TransactionPageResponse
import com.moasallim.api.application.transaction.response.TransactionResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.transaction.TransactionType
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
@Transactional(readOnly = true)
class TransactionFacade(
    private val transactionService: TransactionService,
    private val budgetBookService: BudgetBookService,
    private val categoryService: CategoryService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: TransactionCreateRequest): TransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        budgetBookService.validateBookMember(bookId, request.memberId)
        val transaction = transactionService.create(
            budgetBookId = bookId,
            categoryId = request.categoryId,
            memberId = request.memberId,
            type = request.type,
            amount = request.amount,
            description = request.description,
            transactionDate = request.transactionDate,
            paymentType = request.paymentType,
            paymentDetail = request.paymentDetail,
            accountNumber = request.accountNumber,
        )
        return enrichTransactionResponse(transaction)
    }

    fun getTransactions(
        bookId: Long,
        memberId: Long,
        year: Int?,
        month: Int?,
        type: TransactionType?,
        categoryId: Long?,
        filterMemberId: Long?,
        page: Int,
        size: Int,
    ): TransactionPageResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate = if (year != null && month != null) LocalDate.of(year, month, 1) else null
        val endDate = startDate?.withDayOfMonth(startDate.lengthOfMonth())

        val pageable = PageRequest.of(page, size)
        val pageResult = transactionService.getByBudgetBookIdWithFilters(
            budgetBookId = bookId,
            startDate = startDate,
            endDate = endDate,
            type = type,
            categoryId = categoryId,
            memberId = filterMemberId,
            pageable = pageable,
        )

        val content = pageResult.content.map { enrichTransactionResponse(it) }

        return TransactionPageResponse(
            content = content,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
            page = page,
            size = size,
        )
    }

    fun getById(bookId: Long, txId: Long, memberId: Long): TransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val transaction = transactionService.getById(txId)
        return enrichTransactionResponse(transaction)
    }

    @Transactional
    fun update(bookId: Long, txId: Long, memberId: Long, request: TransactionUpdateRequest): TransactionResponse {
        budgetBookService.validateMembership(bookId, memberId)
        budgetBookService.validateBookMember(bookId, request.memberId)
        val transaction = transactionService.update(
            id = txId,
            categoryId = request.categoryId,
            memberId = request.memberId,
            type = request.type,
            amount = request.amount,
            description = request.description,
            transactionDate = request.transactionDate,
            paymentType = request.paymentType,
            paymentDetail = request.paymentDetail,
            accountNumber = request.accountNumber,
        )
        return enrichTransactionResponse(transaction)
    }

    @Transactional
    fun delete(bookId: Long, txId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        transactionService.delete(txId)
    }

    private fun enrichTransactionResponse(transaction: com.moasallim.api.domain.transaction.Transaction): TransactionResponse {
        val category = try { categoryService.getById(transaction.categoryId) } catch (_: Exception) { null }
        val bookMember = try { budgetBookService.getBudgetBookMemberById(transaction.memberId) } catch (_: Exception) { null }
        return TransactionResponse.from(
            transaction = transaction,
            categoryName = category?.name,
            memberNickname = bookMember?.nickname,
        )
    }
}
