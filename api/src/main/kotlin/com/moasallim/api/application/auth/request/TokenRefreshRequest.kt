package com.moasallim.api.application.auth.request

data class TokenRefreshRequest(
    val refreshToken: String,
)
