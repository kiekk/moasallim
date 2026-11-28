package com.moasallim.api.domain.asset

interface AssetAccountRepository {
    fun save(assetAccount: AssetAccount): AssetAccount
    fun findById(id: Long): AssetAccount?
    fun findAllByBudgetBookIdAndIsActiveTrue(budgetBookId: Long): List<AssetAccount>
    fun findAllByBudgetBookId(budgetBookId: Long): List<AssetAccount>
    fun findAllByOwnerMemberId(ownerMemberId: Long): List<AssetAccount>
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
