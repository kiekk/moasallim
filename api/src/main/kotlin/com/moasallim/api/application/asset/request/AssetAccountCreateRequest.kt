package com.moasallim.api.application.asset.request

import com.moasallim.api.domain.asset.AssetType

data class AssetAccountCreateRequest(
    val name: String,
    val type: AssetType,
    val ownerMemberId: Long? = null,
)
