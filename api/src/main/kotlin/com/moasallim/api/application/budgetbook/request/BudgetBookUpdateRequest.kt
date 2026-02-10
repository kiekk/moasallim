package com.moasallim.api.application.budgetbook.request

data class BudgetBookUpdateRequest(
    val name: String,
    val description: String? = null,
)
