package com.moasallim.api.application.budgetbook.request

data class BudgetBookCreateRequest(
    val name: String,
    val description: String? = null,
)
