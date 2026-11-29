package com.moasallim.api.application.asset.response

import com.moasallim.api.domain.asset.AssetAccount
import com.moasallim.api.domain.asset.AssetType

data class AssetAccountResponse(
    val id: Long,
    val name: String,
    val type: AssetType,
    val ownerMemberId: Long?,
    val ownerNickname: String?,
    val sortOrder: Int,
) {
    companion object {
        fun from(account: AssetAccount, ownerNickname: String?): AssetAccountResponse {
            return AssetAccountResponse(
                id = account.id!!,
                name = account.name,
                type = account.type,
                ownerMemberId = account.ownerMemberId,
                ownerNickname = ownerNickname,
                sortOrder = account.sortOrder,
            )
        }
    }
}
