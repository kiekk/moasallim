package com.moasallim.api.application.asset.response

import com.moasallim.api.domain.asset.AssetType

data class AssetSummaryResponse(
    val year: Int,
    val month: Int,
    val netWorth: Long,
    val totalAssets: Long,
    val totalLiabilities: Long,
    val previousNetWorth: Long?,
    val change: Long?,
    val accounts: List<Account>,
) {
    data class Account(
        val id: Long,
        val name: String,
        val type: AssetType,
        val ownerMemberId: Long?,
        val ownerNickname: String?,
        val balance: Long,
        val balanceYear: Int?,
        val balanceMonth: Int?,
    )
}
