package com.moasallim.api.application.transaction.request

import com.moasallim.api.domain.transaction.PaymentType
import com.moasallim.api.domain.transaction.TransactionType
import java.time.LocalDate

data class TransactionCreateRequest(
    val categoryId: Long,
    val memberId: Long,
    val type: TransactionType,
    val amount: Long,
    val description: String? = null,
    val transactionDate: LocalDate,
    val paymentType: PaymentType? = null,
    val paymentDetail: String? = null,
    val accountNumber: String? = null,
)
