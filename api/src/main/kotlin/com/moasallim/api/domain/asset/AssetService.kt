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
        sortOrder: Int?,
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

    @Transactional
    fun clearOwner(bookMemberId: Long) {
        assetAccountRepository.findAllByOwnerMemberId(bookMemberId).forEach { it.clearOwner() }
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        val accountIds = assetAccountRepository.findAllByBudgetBookId(budgetBookId).map { it.id!! }
        if (accountIds.isNotEmpty()) {
            assetBalanceRepository.deleteAllByAssetAccountIdIn(accountIds)
        }
        assetAccountRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    fun getNetWorth(budgetBookId: Long, year: Int, month: Int): NetWorth {
        validateYearMonth(year, month)
        val accounts = getActiveAccounts(budgetBookId)
        return calculateNetWorth(accounts, readBalances(accounts), year, month)
    }

    fun getNetWorthTrend(budgetBookId: Long, year: Int, month: Int): List<NetWorth> {
        validateYearMonth(year, month)
        val accounts = getActiveAccounts(budgetBookId)
        val balances = readBalances(accounts)
        val endIndex = year * 12 + (month - 1)
        return (endIndex - TREND_MONTHS + 1..endIndex).map { index ->
            calculateNetWorth(accounts, balances, index / 12, index % 12 + 1)
        }
    }

    private fun validateYearMonth(year: Int, month: Int) {
        if (year !in 1..9999 || month !in 1..12) throw CoreException(ErrorType.BAD_REQUEST)
    }

    private fun readBalances(accounts: List<AssetAccount>): Map<Long, List<AssetBalance>> {
        if (accounts.isEmpty()) return emptyMap()
        return assetBalanceRepository.findAllByAssetAccountIdIn(accounts.map { it.id!! })
            .groupBy { it.assetAccountId }
    }

    private fun calculateNetWorth(
        accounts: List<AssetAccount>,
        balances: Map<Long, List<AssetBalance>>,
        year: Int,
        month: Int,
    ): NetWorth {
        val target = year * 12 + month
        val rows = accounts.map { account ->
            val latest = balances[account.id]
                .orEmpty()
                .filter { it.year * 12 + it.month <= target }
                .maxByOrNull { it.year * 12 + it.month }
            AccountBalance(account, latest?.amount ?: 0L, latest?.year, latest?.month)
        }
        val liabilities = rows.filter { it.account.type.isLiability }.sumOf { it.amount }
        val assets = rows.filterNot { it.account.type.isLiability }.sumOf { it.amount }
        return NetWorth(year, month, assets, liabilities, assets - liabilities, rows)
    }

    companion object {
        private const val TREND_MONTHS = 12
    }
}
