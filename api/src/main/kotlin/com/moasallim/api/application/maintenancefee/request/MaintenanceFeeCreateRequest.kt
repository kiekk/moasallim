package com.moasallim.api.application.maintenancefee.request

import java.time.LocalDate

data class MaintenanceFeeCreateRequest(
    val year: Int,
    val month: Int,
    val amount: Long,
    val paidDate: LocalDate? = null,
    val notes: String? = null,
)
