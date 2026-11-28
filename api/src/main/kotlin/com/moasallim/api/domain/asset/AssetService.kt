package com.moasallim.api.domain.asset

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AssetService(
    private val assetAccountRepository: AssetAccountRepository,
    private val assetBalanceRepository: AssetBalanceRepository,
) {

    @Transactional
    fun createAccount(budgetBookId: Long, name: String, type: AssetType, ownerMemberId: Long?): AssetAccount {
        return assetAccountRepository.save(AssetAccount.create(budgetBookId, name, type, ownerMemberId))
    }

    fun getActiveAccounts(budgetBookId: Long): List<AssetAccount> {
        return assetAccountRepository.findAllByBudgetBookIdAndIsActiveTrue(budgetBookId)
            .sortedWith(compareBy({ it.sortOrder }, { it.id }))
    }

    fun getAccount(budgetBookId: Long, assetId: Long): AssetAccount {
        val account = assetAccountRepository.findById(assetId)
        if (account == null || account.budgetBookId != budgetBookId || !account.isActive) {
            throw CoreException(ErrorType.ASSET_ACCOUNT_NOT_FOUND)
        }
        return account
    }

    @Transactional
    fun updateAccount(
        budgetBookId: Long,
        assetId: Long,
        name: String,
        type: AssetType,
        ownerMemberId: Long?,
        sortOrder: Int,
    ): AssetAccount {
        val account = getAccount(budgetBookId, assetId)
        account.update(name, type, ownerMemberId, sortOrder)
        return account
    }

    @Transactional
    fun deactivateAccount(budgetBookId: Long, assetId: Long) {
        getAccount(budgetBookId, assetId).deactivate()
    }

    @Transactional
    fun setBalance(budgetBookId: Long, assetId: Long, year: Int, month: Int, amount: Long): AssetBalance {
        val account = getAccount(budgetBookId, assetId)
        val existing = assetBalanceRepository.findByAssetAccountIdAndYearAndMonth(account.id!!, year, month)

        return if (existing != null) {
            existing.updateAmount(amount)
            existing
        } else {
            assetBalanceRepository.save(AssetBalance.create(account.id!!, year, month, amount))
        }
    }
}
