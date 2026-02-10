package com.moasallim.api.application.budgetbook.request

data class JoinByInviteCodeRequest(
    val inviteCode: String,
    val nickname: String? = null,
)
