package com.moasallim.api.infrastructure.asset

import com.moasallim.api.domain.asset.AssetBalance
import com.moasallim.api.domain.asset.AssetBalanceRepository
import org.springframework.stereotype.Repository

@Repository
class AssetBalanceRepositoryImpl(
    private val assetBalanceJpaRepository: AssetBalanceJpaRepository,
) : AssetBalanceRepository {

    override fun save(assetBalance: AssetBalance): AssetBalance {
        return assetBalanceJpaRepository.save(assetBalance)
    }

    override fun findByAssetAccountIdAndYearAndMonth(assetAccountId: Long, year: Int, month: Int): AssetBalance? {
        return assetBalanceJpaRepository.findByAssetAccountIdAndYearAndMonth(assetAccountId, year, month)
    }

    override fun findAllByAssetAccountIdIn(assetAccountIds: Collection<Long>): List<AssetBalance> {
        return assetBalanceJpaRepository.findAllByAssetAccountIdIn(assetAccountIds)
    }

    override fun deleteAllByAssetAccountIdIn(assetAccountIds: Collection<Long>) {
        assetBalanceJpaRepository.deleteAllByAssetAccountIdIn(assetAccountIds)
    }
}
