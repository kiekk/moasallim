package com.moasallim.api.application.stats

import com.moasallim.api.application.budget.MonthlyBudgetFacade
import com.moasallim.api.application.budget.request.MonthlyBudgetRequest
import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.category.CategoryFacade
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.transaction.TransactionFacade
import com.moasallim.api.application.transaction.request.TransactionCreateRequest
import com.moasallim.api.domain.budgetbook.BudgetBookMemberRepository
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate

class StatsFacadeTest @Autowired constructor(
    private val statsFacade: StatsFacade,
    private val transactionFacade: TransactionFacade,
    private val budgetBookFacade: BudgetBookFacade,
    private val monthlyBudgetFacade: MonthlyBudgetFacade,
    private val categoryFacade: CategoryFacade,
    private val memberRepository: MemberRepository,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
) : IntegrationTest() {

    private lateinit var member: Member
    private var bookId: Long = 0L
    private var bookMemberId: Long = 0L
    private var expenseCategoryId: Long = 0L
    private var incomeCategoryId: Long = 0L

    @BeforeEach
    fun setUp() {
        member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookFacade.create(member.id!!, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id

        val bookMember = budgetBookMemberRepository.findAllByBudgetBookId(bookId).first()
        bookMemberId = bookMember.id!!

        val expenseCategory = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("테스트 지출", CategoryType.EXPENSE, null, null, 100)
        )
        expenseCategoryId = expenseCategory.id

        val incomeCategory = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("테스트 수입", CategoryType.INCOME, null, null, 100)
        )
        incomeCategoryId = incomeCategory.id
    }

    private fun createExpense(amount: Long, date: LocalDate, description: String = "지출") {
        transactionFacade.create(
            bookId, member.id!!,
            TransactionCreateRequest(expenseCategoryId, bookMemberId, TransactionType.EXPENSE, amount, description, date)
        )
    }

    private fun createIncome(amount: Long, date: LocalDate, description: String = "수입") {
        transactionFacade.create(
            bookId, member.id!!,
            TransactionCreateRequest(incomeCategoryId, bookMemberId, TransactionType.INCOME, amount, description, date)
        )
    }

    @Test
    @DisplayName("대시보드 요약 정보를 조회할 수 있다")
    fun getDashboard() {
        // given
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 1, member.id!!, MonthlyBudgetRequest(3000000))
        createIncome(5000000, LocalDate.of(2025, 1, 1))
        createExpense(1500000, LocalDate.of(2025, 1, 10))
        createExpense(500000, LocalDate.of(2025, 1, 20))

        // when
        val dashboard = statsFacade.getDashboard(bookId, 2025, 1, member.id!!)

        // then
        assertThat(dashboard.budget.amount).isEqualTo(3000000)
        assertThat(dashboard.budget.usedAmount).isEqualTo(2000000)
        assertThat(dashboard.summary.totalIncome).isEqualTo(5000000)
        assertThat(dashboard.summary.totalExpense).isEqualTo(2000000)
        assertThat(dashboard.summary.balance).isEqualTo(3000000)
    }

    @Test
    @DisplayName("전월 대비 증감 정보를 확인할 수 있다")
    fun getDashboardComparison() {
        // given - 12월 데이터
        createIncome(3000000, LocalDate.of(2024, 12, 1))
        createExpense(2000000, LocalDate.of(2024, 12, 15))

        // given - 1월 데이터
        createIncome(5000000, LocalDate.of(2025, 1, 1))
        createExpense(1000000, LocalDate.of(2025, 1, 15))

        // when
        val dashboard = statsFacade.getDashboard(bookId, 2025, 1, member.id!!)

        // then
        assertThat(dashboard.comparison.previousBalance).isEqualTo(1000000) // 3M - 2M
        assertThat(dashboard.comparison.currentBalance).isEqualTo(4000000)  // 5M - 1M
        assertThat(dashboard.comparison.direction).isEqualTo("UP")
    }

    @Test
    @DisplayName("Top N 지출 내역을 조회할 수 있다")
    fun getTopExpenses() {
        // given
        createExpense(50000, LocalDate.of(2025, 1, 1), "점심")
        createExpense(30000, LocalDate.of(2025, 1, 5), "커피")
        createExpense(80000, LocalDate.of(2025, 1, 10), "저녁")

        // when
        val topExpenses = statsFacade.getTopExpenses(bookId, 2025, 1, 2, member.id!!)

        // then
        assertThat(topExpenses).hasSize(2)
        assertThat(topExpenses[0].amount).isEqualTo(80000)
        assertThat(topExpenses[1].amount).isEqualTo(50000)
    }

    @Test
    @DisplayName("최근 거래 내역을 조회할 수 있다")
    fun getRecentTransactions() {
        // given
        createExpense(10000, LocalDate.of(2025, 1, 1))
        createIncome(5000000, LocalDate.of(2025, 1, 15))

        // when
        val recent = statsFacade.getRecentTransactions(bookId, member.id!!, null, null, null, 10)

        // then
        assertThat(recent).hasSize(2)
    }

    @Test
    @DisplayName("월별 추이를 조회할 수 있다")
    fun getMonthlyTrend() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 15))
        createIncome(500000, LocalDate.of(2025, 1, 1))
        createExpense(200000, LocalDate.of(2025, 3, 15))

        // when
        val trend = statsFacade.getMonthlyTrend(bookId, 2025, member.id!!)

        // then
        assertThat(trend.items).hasSize(12)
        assertThat(trend.items[0].totalExpense).isEqualTo(100000) // 1월
        assertThat(trend.items[0].totalIncome).isEqualTo(500000)
        assertThat(trend.items[2].totalExpense).isEqualTo(200000) // 3월
    }

    @Test
    @DisplayName("일별 추이를 조회할 수 있다")
    fun getDailyTrend() {
        // given
        createExpense(10000, LocalDate.of(2025, 1, 1))
        createExpense(20000, LocalDate.of(2025, 1, 1))
        createIncome(50000, LocalDate.of(2025, 1, 15))

        // when
        val trend = statsFacade.getDailyTrend(bookId, 2025, 1, member.id!!)

        // then
        assertThat(trend.items).hasSize(31) // 1월은 31일
        assertThat(trend.items[0].totalExpense).isEqualTo(30000) // 1일
        assertThat(trend.items[14].totalIncome).isEqualTo(50000) // 15일
    }

    @Test
    @DisplayName("카테고리별 현황을 조회할 수 있다")
    fun getCategoryBreakdown() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 10))
        createIncome(500000, LocalDate.of(2025, 1, 1))

        // when
        val breakdown = statsFacade.getCategoryBreakdown(bookId, 2025, 1, member.id!!)

        // then
        assertThat(breakdown.items).hasSize(2)
        assertThat(breakdown.items.sumOf { it.totalAmount }).isEqualTo(600000)
    }
}
