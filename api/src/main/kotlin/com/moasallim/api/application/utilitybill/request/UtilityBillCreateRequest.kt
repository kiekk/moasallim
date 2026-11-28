package com.moasallim.api.application.utilitybill.request

import com.moasallim.api.domain.utilitybill.UtilityBillType

data class UtilityBillCreateRequest(
    val year: Int,
    val month: Int,
    val type: UtilityBillType,
    val amount: Long,
    val notes: String? = null,
)
