package com.moasallim.api.application.asset.response

import com.moasallim.api.domain.asset.NetWorth

data class AssetTrendResponse(
    val year: Int,
    val month: Int,
    val netWorth: Long,
    val totalAssets: Long,
    val totalLiabilities: Long,
) {
    companion object {
        fun from(netWorth: NetWorth): AssetTrendResponse {
            return AssetTrendResponse(
                year = netWorth.year,
                month = netWorth.month,
                netWorth = netWorth.netWorth,
                totalAssets = netWorth.totalAssets,
                totalLiabilities = netWorth.totalLiabilities,
            )
        }
    }
}
