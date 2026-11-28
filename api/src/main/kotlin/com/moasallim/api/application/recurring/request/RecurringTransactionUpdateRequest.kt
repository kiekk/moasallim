package com.moasallim.api.application.recurring.request

import com.moasallim.api.domain.transaction.PaymentType
import com.moasallim.api.domain.transaction.TransactionType

data class RecurringTransactionUpdateRequest(
    val categoryId: Long,
    val memberId: Long,
    val type: TransactionType,
    val amount: Long,
    val description: String? = null,
    val paymentType: PaymentType? = null,
    val paymentDetail: String? = null,
    val accountNumber: String? = null,
    val dayOfMonth: Int = 1,
)
