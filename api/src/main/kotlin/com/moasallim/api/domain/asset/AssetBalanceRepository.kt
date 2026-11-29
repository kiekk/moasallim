package com.moasallim.api.domain.asset

interface AssetBalanceRepository {
    fun save(assetBalance: AssetBalance): AssetBalance
    fun findByAssetAccountIdAndYearAndMonth(assetAccountId: Long, year: Int, month: Int): AssetBalance?
    fun findAllByAssetAccountIdIn(assetAccountIds: Collection<Long>): List<AssetBalance>
    fun deleteAllByAssetAccountIdIn(assetAccountIds: Collection<Long>)
}
