package com.moasallim.api.infrastructure.asset

import com.moasallim.api.domain.asset.AssetBalance
import org.springframework.data.jpa.repository.JpaRepository

interface AssetBalanceJpaRepository : JpaRepository<AssetBalance, Long> {
    fun findByAssetAccountIdAndYearAndMonth(assetAccountId: Long, year: Int, month: Int): AssetBalance?
    fun findAllByAssetAccountIdIn(assetAccountIds: Collection<Long>): List<AssetBalance>
    fun deleteAllByAssetAccountIdIn(assetAccountIds: Collection<Long>)
}
