package com.moasallim.api.infrastructure.asset

import com.moasallim.api.domain.asset.AssetAccount
import org.springframework.data.jpa.repository.JpaRepository

interface AssetAccountJpaRepository : JpaRepository<AssetAccount, Long> {
    fun findAllByBudgetBookIdAndIsActiveTrue(budgetBookId: Long): List<AssetAccount>
    fun findAllByBudgetBookId(budgetBookId: Long): List<AssetAccount>
    fun findAllByOwnerMemberId(ownerMemberId: Long): List<AssetAccount>
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
