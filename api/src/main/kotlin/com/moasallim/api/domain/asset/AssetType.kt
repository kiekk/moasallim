package com.moasallim.api.domain.asset

enum class AssetType(val isLiability: Boolean) {
    DEPOSIT(false),
    SAVINGS(false),
    INVESTMENT(false),
    REAL_ESTATE(false),
    OTHER(false),
    LOAN(true),
}
