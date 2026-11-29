package com.moasallim.api.infrastructure.asset

import com.moasallim.api.domain.asset.AssetAccount
import com.moasallim.api.domain.asset.AssetAccountRepository
import org.springframework.stereotype.Repository

@Repository
class AssetAccountRepositoryImpl(
    private val assetAccountJpaRepository: AssetAccountJpaRepository,
) : AssetAccountRepository {

    override fun save(assetAccount: AssetAccount): AssetAccount {
        return assetAccountJpaRepository.save(assetAccount)
    }

    override fun findById(id: Long): AssetAccount? {
        return assetAccountJpaRepository.findById(id).orElse(null)
    }

    override fun findAllByBudgetBookIdAndIsActiveTrue(budgetBookId: Long): List<AssetAccount> {
        return assetAccountJpaRepository.findAllByBudgetBookIdAndIsActiveTrue(budgetBookId)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<AssetAccount> {
        return assetAccountJpaRepository.findAllByBudgetBookId(budgetBookId)
    }

    override fun findAllByOwnerMemberId(ownerMemberId: Long): List<AssetAccount> {
        return assetAccountJpaRepository.findAllByOwnerMemberId(ownerMemberId)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        assetAccountJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
