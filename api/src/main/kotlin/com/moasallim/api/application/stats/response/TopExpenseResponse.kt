package com.moasallim.api.application.stats.response

import java.time.LocalDate

data class TopExpenseResponse(
    val id: Long,
    val categoryName: String?,
    val memberNickname: String?,
    val amount: Long,
    val description: String?,
    val transactionDate: LocalDate,
)
