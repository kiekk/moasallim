package com.moasallim.api.application.transaction.response

data class TransactionPageResponse(
    val content: List<TransactionResponse>,
    val totalElements: Long,
    val totalPages: Int,
    val page: Int,
    val size: Int,
)
