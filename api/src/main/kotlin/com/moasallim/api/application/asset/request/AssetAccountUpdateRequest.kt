package com.moasallim.api.application.asset.request

import com.moasallim.api.domain.asset.AssetType

data class AssetAccountUpdateRequest(
    val name: String,
    val type: AssetType,
    val ownerMemberId: Long? = null,
    val sortOrder: Int? = null,
)
