package com.moasallim.api.application.spendingoal.request

data class SpendingGoalCreateRequest(
    val name: String,
    val categoryId: Long? = null,
    val year: Int,
    val month: Int,
    val targetAmount: Long,
)
