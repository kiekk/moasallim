package com.moasallim.api.interfaces.api.stats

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
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

class StatsControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
    private val transactionFacade: TransactionFacade,
    private val categoryFacade: CategoryFacade,
    private val monthlyBudgetFacade: MonthlyBudgetFacade,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
) : E2ETest() {

    private var bookId: Long = 0L
    private var bookMemberId: Long = 0L
    private var expenseCategoryId: Long = 0L
    private var incomeCategoryId: Long = 0L

    @BeforeEach
    fun setUp() {
        val book = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id

        val bookMember = budgetBookMemberRepository.findAllByBudgetBookId(bookId).first()
        bookMemberId = bookMember.id!!

        val expenseCategory = categoryFacade.create(
            bookId, testMemberId,
            CategoryCreateRequest("테스트 지출", CategoryType.EXPENSE, null, null, 100)
        )
        expenseCategoryId = expenseCategory.id

        val incomeCategory = categoryFacade.create(
            bookId, testMemberId,
            CategoryCreateRequest("테스트 수입", CategoryType.INCOME, null, null, 100)
        )
        incomeCategoryId = incomeCategory.id
    }

    private fun createExpense(amount: Long, date: LocalDate) {
        transactionFacade.create(
            bookId, testMemberId,
            TransactionCreateRequest(expenseCategoryId, bookMemberId, TransactionType.EXPENSE, amount, "지출", date)
        )
    }

    private fun createIncome(amount: Long, date: LocalDate) {
        transactionFacade.create(
            bookId, testMemberId,
            TransactionCreateRequest(incomeCategoryId, bookMemberId, TransactionType.INCOME, amount, "수입", date)
        )
    }

    @Test
    @DisplayName("대시보드 요약 정보를 조회할 수 있다")
    fun getDashboard() {
        // given
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 1, testMemberId, MonthlyBudgetRequest(3000000))
        createIncome(5000000, LocalDate.of(2025, 1, 1))
        createExpense(2000000, LocalDate.of(2025, 1, 15))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/dashboard?year=2025&month=1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.budget.amount").value(3000000))
            .andExpect(jsonPath("$.data.budget.usedAmount").value(2000000))
            .andExpect(jsonPath("$.data.summary.totalIncome").value(5000000))
            .andExpect(jsonPath("$.data.summary.totalExpense").value(2000000))
            .andExpect(jsonPath("$.data.summary.balance").value(3000000))
    }

    @Test
    @DisplayName("Top N 지출 내역을 조회할 수 있다")
    fun getTopExpenses() {
        // given
        createExpense(50000, LocalDate.of(2025, 1, 1))
        createExpense(80000, LocalDate.of(2025, 1, 10))
        createExpense(30000, LocalDate.of(2025, 1, 15))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/top-expenses?year=2025&month=1&limit=2")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].amount").value(80000))
    }

    @Test
    @DisplayName("최근 거래 내역을 조회할 수 있다")
    fun getRecentTransactions() {
        // given
        createExpense(10000, LocalDate.of(2025, 1, 1))
        createIncome(5000000, LocalDate.of(2025, 1, 15))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/recent?limit=10")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(2))
    }

    @Test
    @DisplayName("월별 추이를 조회할 수 있다")
    fun getMonthlyTrend() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 15))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/monthly-trend?year=2025")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.items.length()").value(12))
            .andExpect(jsonPath("$.data.items[0].totalExpense").value(100000))
    }

    @Test
    @DisplayName("일별 추이를 조회할 수 있다")
    fun getDailyTrend() {
        // given
        createExpense(10000, LocalDate.of(2025, 1, 1))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/daily-trend?year=2025&month=1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.items.length()").value(31))
            .andExpect(jsonPath("$.data.items[0].totalExpense").value(10000))
    }

    @Test
    @DisplayName("카테고리별 현황을 조회할 수 있다")
    fun getCategoryBreakdown() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 10))
        createIncome(500000, LocalDate.of(2025, 1, 1))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/category-breakdown?year=2025&month=1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.items.length()").value(2))
    }

    @Test
    @DisplayName("카테고리 비율은 수입과 지출을 섞지 않고 같은 종류 안에서 계산한다")
    fun categoryBreakdownPercentagePerType() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 10))
        createIncome(500000, LocalDate.of(2025, 1, 1))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/category-breakdown?year=2025&month=1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.items[?(@.type == 'EXPENSE')].percentage").value(100.0))
            .andExpect(jsonPath("$.data.items[?(@.type == 'INCOME')].percentage").value(100.0))
    }

    @Test
    @DisplayName("연간 추이를 조회할 수 있다")
    fun getAnnualTrend() {
        // given
        createExpense(100000, LocalDate.of(2025, 1, 15))

        // when & then
        performGet("/api/v1/budget-books/$bookId/stats/annual-trend?startYear=2024&endYear=2025")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.items.length()").value(2))
    }
}
