package com.moasallim.api.application.utilitybill.request

data class UtilityBillUpdateRequest(
    val amount: Long,
    val notes: String? = null,
)
