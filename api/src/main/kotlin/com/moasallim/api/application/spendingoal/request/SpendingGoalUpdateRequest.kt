package com.moasallim.api.application.spendingoal.request

data class SpendingGoalUpdateRequest(
    val name: String,
    val targetAmount: Long,
)
