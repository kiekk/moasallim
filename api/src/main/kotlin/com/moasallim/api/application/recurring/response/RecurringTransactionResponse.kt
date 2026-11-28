package com.moasallim.api.application.recurring.response

import com.moasallim.api.domain.recurring.RecurringTransaction
import java.time.LocalDateTime

data class RecurringTransactionResponse(
    val id: Long,
    val budgetBookId: Long,
    val categoryId: Long,
    val memberId: Long,
    val type: String,
    val amount: Long,
    val description: String?,
    val paymentType: String?,
    val paymentDetail: String?,
    val accountNumber: String?,
    val dayOfMonth: Int,
    val isActive: Boolean,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(recurringTransaction: RecurringTransaction): RecurringTransactionResponse {
            return RecurringTransactionResponse(
                id = recurringTransaction.id!!,
                budgetBookId = recurringTransaction.budgetBookId,
                categoryId = recurringTransaction.categoryId,
                memberId = recurringTransaction.memberId,
                type = recurringTransaction.type.name,
                amount = recurringTransaction.amount,
                description = recurringTransaction.description,
                paymentType = recurringTransaction.paymentType?.name,
                paymentDetail = recurringTransaction.paymentDetail,
                accountNumber = recurringTransaction.accountNumber,
                dayOfMonth = recurringTransaction.dayOfMonth,
                isActive = recurringTransaction.isActive,
                createdAt = recurringTransaction.createdAt,
                updatedAt = recurringTransaction.updatedAt,
            )
        }
    }
}
