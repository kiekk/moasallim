package com.moasallim.api.application.maintenancefee.request

import java.time.LocalDate

data class MaintenanceFeeUpdateRequest(
    val amount: Long,
    val paidDate: LocalDate? = null,
    val notes: String? = null,
)
