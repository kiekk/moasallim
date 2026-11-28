package com.moasallim.api.application.asset

import com.moasallim.api.application.asset.request.AssetAccountCreateRequest
import com.moasallim.api.application.asset.request.AssetAccountUpdateRequest
import com.moasallim.api.application.asset.request.AssetBalanceRequest
import com.moasallim.api.application.asset.response.AssetAccountResponse
import com.moasallim.api.application.asset.response.AssetBalanceResponse
import com.moasallim.api.application.asset.response.AssetSummaryResponse
import com.moasallim.api.application.asset.response.AssetTrendResponse
import com.moasallim.api.domain.asset.AssetService
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.member.MemberService
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class AssetFacade(
    private val assetService: AssetService,
    private val budgetBookService: BudgetBookService,
    private val memberService: MemberService,
) {

    @Transactional
    fun createAccount(bookId: Long, memberId: Long, request: AssetAccountCreateRequest): AssetAccountResponse {
        budgetBookService.validateMembership(bookId, memberId)
        validateOwner(bookId, request.ownerMemberId)
        val account = assetService.createAccount(bookId, request.name, request.type, request.ownerMemberId)
        return AssetAccountResponse.from(account, nicknames(bookId)[account.ownerMemberId])
    }

    fun getAccounts(bookId: Long, memberId: Long): List<AssetAccountResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val nicknames = nicknames(bookId)
        return assetService.getActiveAccounts(bookId)
            .map { AssetAccountResponse.from(it, nicknames[it.ownerMemberId]) }
    }

    @Transactional
    fun updateAccount(bookId: Long, assetId: Long, memberId: Long, request: AssetAccountUpdateRequest): AssetAccountResponse {
        budgetBookService.validateMembership(bookId, memberId)
        validateOwner(bookId, request.ownerMemberId)
        val account = assetService.updateAccount(
            bookId, assetId, request.name, request.type, request.ownerMemberId, request.sortOrder,
        )
        return AssetAccountResponse.from(account, nicknames(bookId)[account.ownerMemberId])
    }

    @Transactional
    fun deleteAccount(bookId: Long, assetId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        assetService.deactivateAccount(bookId, assetId)
    }

    @Transactional
    fun setBalance(bookId: Long, assetId: Long, year: Int, month: Int, memberId: Long, request: AssetBalanceRequest): AssetBalanceResponse {
        budgetBookService.validateMembership(bookId, memberId)
        return AssetBalanceResponse.from(assetService.setBalance(bookId, assetId, year, month, request.amount))
    }

    fun getSummary(bookId: Long, year: Int, month: Int, memberId: Long): AssetSummaryResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val current = assetService.getNetWorth(bookId, year, month)
        val previous = if (month == 1) {
            assetService.getNetWorth(bookId, year - 1, 12)
        } else {
            assetService.getNetWorth(bookId, year, month - 1)
        }
        val hasPrevious = !previous.accounts.all { it.balanceYear == null }
        val nicknames = nicknames(bookId)
        return AssetSummaryResponse(
            year = year,
            month = month,
            netWorth = current.netWorth,
            totalAssets = current.totalAssets,
            totalLiabilities = current.totalLiabilities,
            previousNetWorth = if (hasPrevious) previous.netWorth else null,
            change = if (hasPrevious) current.netWorth - previous.netWorth else null,
            accounts = current.accounts.map {
                AssetSummaryResponse.Account(
                    id = it.account.id!!,
                    name = it.account.name,
                    type = it.account.type,
                    ownerMemberId = it.account.ownerMemberId,
                    ownerNickname = nicknames[it.account.ownerMemberId],
                    balance = it.amount,
                    balanceYear = it.balanceYear,
                    balanceMonth = it.balanceMonth,
                )
            },
        )
    }

    fun getTrend(bookId: Long, year: Int, month: Int, memberId: Long): List<AssetTrendResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return assetService.getNetWorthTrend(bookId, year, month).map { AssetTrendResponse.from(it) }
    }

    private fun validateOwner(bookId: Long, ownerMemberId: Long?) {
        if (ownerMemberId == null) return
        val bookMember = budgetBookService.getBudgetBookMemberById(ownerMemberId)
        if (bookMember.budgetBookId != bookId) {
            throw CoreException(ErrorType.BUDGET_BOOK_MEMBER_NOT_FOUND)
        }
    }

    /** budget_book_members.id -> 화면용 이름 (멤버 별칭 우선, 없으면 회원 닉네임) */
    private fun nicknames(bookId: Long): Map<Long?, String?> {
        return budgetBookService.getMembers(bookId).associate { bm ->
            bm.id to (bm.nickname ?: memberService.getById(bm.memberId).nickname)
        }
    }
}
