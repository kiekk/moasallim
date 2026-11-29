package com.moasallim.api.application.transaction.response

import com.moasallim.api.domain.transaction.Transaction
import java.time.LocalDate

data class TransactionResponse(
    val id: Long,
    val budgetBookId: Long,
    val categoryId: Long,
    val categoryName: String?,
    val memberId: Long,
    val memberNickname: String?,
    val type: String,
    val amount: Long,
    val description: String?,
    val transactionDate: LocalDate,
    val paymentType: String?,
    val paymentDetail: String?,
    val accountNumber: String?,
) {
    companion object {
        fun from(
            transaction: Transaction,
            categoryName: String? = null,
            memberNickname: String? = null,
        ): TransactionResponse {
            return TransactionResponse(
                id = transaction.id!!,
                budgetBookId = transaction.budgetBookId,
                categoryId = transaction.categoryId,
                categoryName = categoryName,
                memberId = transaction.memberId,
                memberNickname = memberNickname,
                type = transaction.type.name,
                amount = transaction.amount,
                description = transaction.description,
                transactionDate = transaction.transactionDate,
                paymentType = transaction.paymentType?.name,
                paymentDetail = transaction.paymentDetail,
                accountNumber = transaction.accountNumber,
            )
        }
    }
}
