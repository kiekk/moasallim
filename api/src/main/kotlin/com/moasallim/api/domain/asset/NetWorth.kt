package com.moasallim.api.domain.asset

data class NetWorth(
    val year: Int,
    val month: Int,
    val totalAssets: Long,
    val totalLiabilities: Long,
    val netWorth: Long,
    val accounts: List<AccountBalance>,
)

data class AccountBalance(
    val account: AssetAccount,
    val amount: Long,
    val balanceYear: Int?,
    val balanceMonth: Int?,
)
