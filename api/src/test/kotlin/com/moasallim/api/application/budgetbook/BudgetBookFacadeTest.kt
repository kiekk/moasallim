package com.moasallim.api.application.budgetbook

import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.budgetbook.request.BudgetBookUpdateRequest
import com.moasallim.api.application.budgetbook.request.JoinByInviteCodeRequest
import com.moasallim.api.domain.asset.AssetAccountRepository
import com.moasallim.api.domain.asset.AssetService
import com.moasallim.api.domain.asset.AssetType
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.domain.foodwaste.FoodWasteService
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeService
import com.moasallim.api.domain.notification.NotificationSettingsService
import com.moasallim.api.domain.recurring.RecurringTransactionService
import com.moasallim.api.domain.spendingoal.SpendingGoalService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.domain.unitprice.UnitPriceService
import com.moasallim.api.domain.unitprice.UnitPriceType
import com.moasallim.api.domain.utilitybill.UtilityBillService
import com.moasallim.api.domain.utilitybill.UtilityBillType
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.IntegrationTest
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import java.math.BigDecimal
import java.time.LocalDate

class BudgetBookFacadeTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
    private val memberRepository: MemberRepository,
    private val categoryService: CategoryService,
    private val assetService: AssetService,
    private val assetAccountRepository: AssetAccountRepository,
    private val recurringTransactionService: RecurringTransactionService,
    private val spendingGoalService: SpendingGoalService,
    private val foodWasteService: FoodWasteService,
    private val utilityBillService: UtilityBillService,
    private val unitPriceService: UnitPriceService,
    private val notificationSettingsService: NotificationSettingsService,
    private val maintenanceFeeService: MaintenanceFeeService,
    private val jdbcTemplate: JdbcTemplate,
    private val transactionService: TransactionService,
) : IntegrationTest() {

    private lateinit var owner: Member
    private lateinit var otherMember: Member

    @BeforeEach
    fun setUp() {
        owner = memberRepository.save(
            Member(email = "owner@test.com", nickname = "소유자", provider = OAuthProvider.GOOGLE, providerId = "owner-1", role = Role.USER)
        )
        otherMember = memberRepository.save(
            Member(email = "other@test.com", nickname = "다른유저", provider = OAuthProvider.GOOGLE, providerId = "other-1", role = Role.USER)
        )
    }

    @Test
    @DisplayName("가계부 생성 시 소유자 멤버와 기본 카테고리가 함께 생성된다")
    fun create() {
        // when
        val response = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("우리집 가계부", "가족용"))

        // then
        assertThat(response.id).isNotNull()
        assertThat(response.name).isEqualTo("우리집 가계부")
        assertThat(response.description).isEqualTo("가족용")
        assertThat(response.ownerId).isEqualTo(owner.id)
        assertThat(response.inviteCode).hasSize(12)

        val categories = categoryService.getAllByBudgetBookId(response.id)
        assertThat(categories).hasSize(15)
    }

    @Test
    @DisplayName("내 가계부 목록을 조회할 수 있다")
    fun getMyBudgetBooks() {
        // given
        budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("가계부1"))
        budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("가계부2"))

        // when
        val books = budgetBookFacade.getMyBudgetBooks(owner.id!!)

        // then
        assertThat(books).hasSize(2)
    }

    @Test
    @DisplayName("가계부를 상세 조회할 수 있다")
    fun getById() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))

        // when
        val found = budgetBookFacade.getById(created.id, owner.id!!)

        // then
        assertThat(found.name).isEqualTo("테스트")
    }

    @Test
    @DisplayName("멤버가 아닌 사용자가 조회 시 예외가 발생한다")
    fun getByIdAccessDenied() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))

        // when & then
        assertThatThrownBy { budgetBookFacade.getById(created.id, otherMember.id!!) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_ACCESS_DENIED)
    }

    @Test
    @DisplayName("소유자가 가계부를 수정할 수 있다")
    fun update() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("원래 이름"))

        // when
        val updated = budgetBookFacade.update(created.id, owner.id!!, BudgetBookUpdateRequest("수정된 이름", "설명"))

        // then
        assertThat(updated.name).isEqualTo("수정된 이름")
        assertThat(updated.description).isEqualTo("설명")
    }

    @Test
    @DisplayName("초대 코드로 다른 사용자가 가계부에 참여할 수 있다")
    fun joinByInviteCode() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))

        // when
        val joined = budgetBookFacade.joinByInviteCode(
            otherMember.id!!,
            JoinByInviteCodeRequest(created.inviteCode, "멤버닉네임")
        )

        // then
        assertThat(joined.id).isEqualTo(created.id)

        val members = budgetBookFacade.getMembers(created.id, owner.id!!)
        assertThat(members).hasSize(2)
    }

    @Test
    @DisplayName("멤버 목록을 조회할 수 있다")
    fun getMembers() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))

        // when
        val members = budgetBookFacade.getMembers(created.id, owner.id!!)

        // then
        assertThat(members).hasSize(1)
        assertThat(members[0].role).isEqualTo("OWNER")
    }

    @Test
    @DisplayName("소유자가 멤버를 제거할 수 있다")
    fun removeMember() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))

        // when
        budgetBookFacade.removeMember(created.id, otherMember.id!!, owner.id!!)

        // then
        val members = budgetBookFacade.getMembers(created.id, owner.id!!)
        assertThat(members).hasSize(1)
    }

    @Test
    @DisplayName("일반 멤버가 가계부를 탈퇴할 수 있다")
    fun leave() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))

        // when
        budgetBookFacade.leave(created.id, otherMember.id!!)

        // then
        val members = budgetBookFacade.getMembers(created.id, owner.id!!)
        assertThat(members).hasSize(1)
    }

    @Test
    @DisplayName("자산 계좌와 잔액이 있는 가계부도 삭제된다")
    fun deleteWithAssets() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        val account = assetService.createAccount(created.id, "생활비 통장", AssetType.DEPOSIT, null)
        assetService.setBalance(created.id, account.id!!, 2026, 11, 3_200_000)

        // when
        budgetBookFacade.delete(created.id, owner.id!!)

        // then
        assertThat(assetService.getActiveAccounts(created.id)).isEmpty()
    }

    @Test
    @DisplayName("명의자가 지정된 계좌와 비활성 계좌가 있는 가계부도 삭제된다")
    fun deleteWithOwnedAndDeactivatedAssets() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        val ownerBookMemberId = budgetBookFacade.getMembers(created.id, owner.id!!).first().id
        val owned = assetService.createAccount(created.id, "내 통장", AssetType.DEPOSIT, ownerBookMemberId)
        assetService.setBalance(created.id, owned.id!!, 2026, 11, 3_200_000)
        val closed = assetService.createAccount(created.id, "해지 통장", AssetType.SAVINGS, ownerBookMemberId)
        assetService.setBalance(created.id, closed.id!!, 2026, 10, 1_000_000)
        assetService.deactivateAccount(created.id, closed.id!!)

        // when
        budgetBookFacade.delete(created.id, owner.id!!)

        // then
        assertThat(assetAccountRepository.findAllByBudgetBookId(created.id)).isEmpty()
    }

    @Test
    @DisplayName("계좌 명의자인 멤버를 내보내면 그 계좌는 공동이 된다")
    fun removeMemberClearsAssetOwner() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))
        val bookMemberId = budgetBookFacade.getMembers(created.id, owner.id!!).first { it.memberId == otherMember.id }.id
        val account = assetService.createAccount(created.id, "멤버 통장", AssetType.DEPOSIT, bookMemberId)

        // when
        budgetBookFacade.removeMember(created.id, otherMember.id!!, owner.id!!)

        // then
        val found = assetService.getAccount(created.id, account.id!!)
        assertThat(found.ownerMemberId).isNull()
        assertThat(found.isActive).isTrue()
    }

    @Test
    @DisplayName("계좌 명의자인 멤버가 탈퇴하면 그 계좌는 공동이 된다")
    fun leaveClearsAssetOwner() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))
        val bookMemberId = budgetBookFacade.getMembers(created.id, owner.id!!).first { it.memberId == otherMember.id }.id
        val account = assetService.createAccount(created.id, "멤버 통장", AssetType.DEPOSIT, bookMemberId)

        // when
        budgetBookFacade.leave(created.id, otherMember.id!!)

        // then
        val found = assetService.getAccount(created.id, account.id!!)
        assertThat(found.ownerMemberId).isNull()
        assertThat(found.isActive).isTrue()
    }

    @Test
    @DisplayName("소유자가 아닌 멤버의 내보내기 요청이 거절되면 계좌 명의는 그대로다")
    fun rejectedRemoveMemberKeepsAssetOwner() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))
        val ownerBookMemberId = budgetBookFacade.getMembers(created.id, owner.id!!).first { it.memberId == owner.id }.id
        val account = assetService.createAccount(created.id, "내 통장", AssetType.DEPOSIT, ownerBookMemberId)

        // when
        assertThatThrownBy { budgetBookFacade.removeMember(created.id, owner.id!!, otherMember.id!!) }
            .isInstanceOf(CoreException::class.java)

        // then
        assertThat(assetService.getAccount(created.id, account.id!!).ownerMemberId).isEqualTo(ownerBookMemberId)
    }

    @Test
    @DisplayName("정기지출·목표·관리비 등 부가 기록이 있는 가계부도 삭제되고 기록이 남지 않는다")
    fun deleteWithAllRelatedRecords() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        val bookId = created.id
        val bookMemberId = budgetBookFacade.getMembers(bookId, owner.id!!).first().id
        val categoryId = categoryService.getAllByBudgetBookIdAndType(bookId, CategoryType.EXPENSE).first().id!!
        recurringTransactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 850_000, "월세", null, null, null, 5)
        spendingGoalService.create(bookId, categoryId, 2026, 11, 300_000, "식비 줄이기")
        foodWasteService.create(bookId, LocalDate.of(2026, 11, 1), BigDecimal("1.5"), null)
        utilityBillService.create(bookId, 2026, 11, UtilityBillType.GAS, 40_000, null)
        unitPriceService.upsert(bookId, UnitPriceType.GAS, BigDecimal("20.5"), "m³", null)
        notificationSettingsService.getOrCreate(owner.id!!, bookId)
        maintenanceFeeService.create(bookId, 2026, 11, 150_000, null, null)

        // when
        budgetBookFacade.delete(bookId, owner.id!!)

        // then
        val tables = listOf(
            "recurring_transactions", "spending_goals", "food_waste_records", "utility_bills",
            "unit_prices", "notification_settings", "maintenance_fees",
        )
        tables.forEach { table ->
            val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM $table WHERE budget_book_id = ?", Long::class.java, bookId)
            assertThat(count).describedAs(table).isEqualTo(0L)
        }
    }

    @Test
    @DisplayName("소유자가 아닌 멤버가 가계부를 삭제하려 하면 거절되고 기록은 그대로다")
    fun deleteByNonOwnerKeepsRecords() {
        // given
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))
        maintenanceFeeService.create(created.id, 2026, 11, 150_000, null, null)

        // when
        assertThatThrownBy { budgetBookFacade.delete(created.id, otherMember.id!!) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_OWNER_ONLY)

        // then
        val count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM maintenance_fees WHERE budget_book_id = ?", Long::class.java, created.id)
        assertThat(count).isEqualTo(1L)
    }

    private fun joinAndRecord(): Triple<Long, Long, Long> {
        val created = budgetBookFacade.create(owner.id!!, BudgetBookCreateRequest("테스트"))
        budgetBookFacade.joinByInviteCode(otherMember.id!!, JoinByInviteCodeRequest(created.inviteCode, "멤버"))
        val members = budgetBookFacade.getMembers(created.id, owner.id!!)
        val ownerBookMemberId = members.first { it.memberId == owner.id }.id
        val otherBookMemberId = members.first { it.memberId == otherMember.id }.id
        val categoryId = categoryService.getAllByBudgetBookIdAndType(created.id, CategoryType.EXPENSE).first().id!!
        val tx = transactionService.create(
            created.id, categoryId, otherBookMemberId, TransactionType.EXPENSE, 12_000, "점심", LocalDate.of(2026, 11, 1), null, null, null,
        )
        recurringTransactionService.create(created.id, categoryId, otherBookMemberId, TransactionType.EXPENSE, 55_000, "통신비", null, null, null, 10)
        return Triple(created.id, ownerBookMemberId, tx.id!!)
    }

    @Test
    @DisplayName("내역을 쓴 멤버를 내보내면 그 내역과 정기지출은 소유자 이름으로 남는다")
    fun removeMemberHandsOverRecords() {
        // given
        val (bookId, ownerBookMemberId, txId) = joinAndRecord()

        // when
        budgetBookFacade.removeMember(bookId, otherMember.id!!, owner.id!!)

        // then
        assertThat(transactionService.getById(txId).memberId).isEqualTo(ownerBookMemberId)
        assertThat(recurringTransactionService.getAllByBudgetBookId(bookId).map { it.memberId }).containsOnly(ownerBookMemberId)
        assertThat(budgetBookFacade.getMembers(bookId, owner.id!!)).hasSize(1)
    }

    @Test
    @DisplayName("내역을 쓴 멤버가 탈퇴하면 그 내역과 정기지출은 소유자 이름으로 남는다")
    fun leaveHandsOverRecords() {
        // given
        val (bookId, ownerBookMemberId, txId) = joinAndRecord()

        // when
        budgetBookFacade.leave(bookId, otherMember.id!!)

        // then
        assertThat(transactionService.getById(txId).memberId).isEqualTo(ownerBookMemberId)
        assertThat(recurringTransactionService.getAllByBudgetBookId(bookId).map { it.memberId }).containsOnly(ownerBookMemberId)
    }
}
