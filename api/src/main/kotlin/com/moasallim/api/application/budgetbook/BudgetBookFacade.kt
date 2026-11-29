package com.moasallim.api.application.budgetbook

import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.budgetbook.request.BudgetBookUpdateRequest
import com.moasallim.api.application.budgetbook.request.JoinByInviteCodeRequest
import com.moasallim.api.application.budgetbook.response.BudgetBookMemberResponse
import com.moasallim.api.application.budgetbook.response.BudgetBookResponse
import com.moasallim.api.application.budgetbook.response.InviteCodeResponse
import com.moasallim.api.application.maintenancefee.MaintenanceFeeFacade
import com.moasallim.api.domain.asset.AssetService
import com.moasallim.api.domain.budget.MonthlyBudgetService
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.foodwaste.FoodWasteService
import com.moasallim.api.domain.member.MemberService
import com.moasallim.api.domain.notification.NotificationSettingsService
import com.moasallim.api.domain.recurring.RecurringTransactionService
import com.moasallim.api.domain.spendingoal.SpendingGoalService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.unitprice.UnitPriceService
import com.moasallim.api.domain.utilitybill.UtilityBillService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class BudgetBookFacade(
    private val budgetBookService: BudgetBookService,
    private val memberService: MemberService,
    private val categoryService: CategoryService,
    private val transactionService: TransactionService,
    private val monthlyBudgetService: MonthlyBudgetService,
    private val assetService: AssetService,
    private val recurringTransactionService: RecurringTransactionService,
    private val spendingGoalService: SpendingGoalService,
    private val foodWasteService: FoodWasteService,
    private val utilityBillService: UtilityBillService,
    private val unitPriceService: UnitPriceService,
    private val notificationSettingsService: NotificationSettingsService,
    private val maintenanceFeeFacade: MaintenanceFeeFacade,
) {

    @Transactional
    fun create(memberId: Long, request: BudgetBookCreateRequest): BudgetBookResponse {
        val member = memberService.getById(memberId)
        val budgetBook = budgetBookService.create(request.name, request.description, memberId)
        val bookId = budgetBook.id!!
        budgetBookService.addOwner(bookId, memberId, member.nickname)
        categoryService.createDefaultCategories(bookId)
        return BudgetBookResponse.from(budgetBook)
    }

    fun getMyBudgetBooks(memberId: Long): List<BudgetBookResponse> {
        return budgetBookService.getMyBudgetBooks(memberId).map { BudgetBookResponse.from(it) }
    }

    fun getById(bookId: Long, memberId: Long): BudgetBookResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val budgetBook = budgetBookService.getById(bookId)
        return BudgetBookResponse.from(budgetBook)
    }

    @Transactional
    fun update(bookId: Long, memberId: Long, request: BudgetBookUpdateRequest): BudgetBookResponse {
        val budgetBook = budgetBookService.update(bookId, request.name, request.description, memberId)
        return BudgetBookResponse.from(budgetBook)
    }

    @Transactional
    fun delete(bookId: Long, memberId: Long) {
        // 첨부 파일 삭제는 되돌릴 수 없으므로 소유자 확인을 가장 먼저 한다.
        budgetBookService.validateOwnership(bookId, memberId)
        transactionService.deleteAllByBudgetBookId(bookId)
        recurringTransactionService.deleteAllByBudgetBookId(bookId)
        spendingGoalService.deleteAllByBudgetBookId(bookId)
        categoryService.deleteAllByBudgetBookId(bookId)
        monthlyBudgetService.deleteAllByBudgetBookId(bookId)
        assetService.deleteAllByBudgetBookId(bookId)
        foodWasteService.deleteAllByBudgetBookId(bookId)
        utilityBillService.deleteAllByBudgetBookId(bookId)
        unitPriceService.deleteAllByBudgetBookId(bookId)
        notificationSettingsService.deleteAllByBudgetBookId(bookId)
        maintenanceFeeFacade.deleteAllByBudgetBookId(bookId)
        budgetBookService.delete(bookId, memberId)
    }

    @Transactional
    fun generateInviteCode(bookId: Long, memberId: Long): InviteCodeResponse {
        val code = budgetBookService.regenerateInviteCode(bookId, memberId)
        return InviteCodeResponse(inviteCode = code)
    }

    @Transactional
    fun joinByInviteCode(memberId: Long, request: JoinByInviteCodeRequest): BudgetBookResponse {
        val budgetBook = budgetBookService.getByInviteCode(request.inviteCode)
        budgetBookService.addMember(budgetBook.id!!, memberId, request.nickname)
        return BudgetBookResponse.from(budgetBook)
    }

    fun getMembers(bookId: Long, memberId: Long): List<BudgetBookMemberResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val bookMembers = budgetBookService.getMembers(bookId)
        return bookMembers.map { bm ->
            val member = memberService.getById(bm.memberId)
            BudgetBookMemberResponse.from(bm, member.nickname)
        }
    }

    @Transactional
    fun removeMember(bookId: Long, targetMemberId: Long, requesterId: Long) {
        handOverRecords(bookId, targetMemberId)
        budgetBookService.removeMember(bookId, targetMemberId, requesterId)
    }

    @Transactional
    fun leave(bookId: Long, memberId: Long) {
        handOverRecords(bookId, memberId)
        budgetBookService.leave(bookId, memberId)
    }

    /**
     * 나가는 멤버의 기록을 정리한다. 자산 계좌는 공동으로, 거래와 정기지출은 소유자 이름으로 넘긴다.
     * 내역 자체는 가계부의 기록이므로 지우지 않는다.
     */
    private fun handOverRecords(bookId: Long, memberId: Long) {
        val members = budgetBookService.getMembers(bookId)
        val leaving = members.firstOrNull { it.memberId == memberId } ?: return
        if (leaving.isOwner()) return
        val owner = members.first { it.isOwner() }
        assetService.clearOwner(leaving.id!!)
        transactionService.reassignMember(leaving.id!!, owner.id!!)
        recurringTransactionService.reassignMember(leaving.id!!, owner.id!!)
    }
}
