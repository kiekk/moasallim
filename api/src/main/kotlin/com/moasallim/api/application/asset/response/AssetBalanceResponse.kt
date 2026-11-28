package com.moasallim.api.application.asset.response

import com.moasallim.api.domain.asset.AssetBalance

data class AssetBalanceResponse(
    val assetId: Long,
    val year: Int,
    val month: Int,
    val amount: Long,
) {
    companion object {
        fun from(balance: AssetBalance): AssetBalanceResponse {
            return AssetBalanceResponse(
                assetId = balance.assetAccountId,
                year = balance.year,
                month = balance.month,
                amount = balance.amount,
            )
        }
    }
}
