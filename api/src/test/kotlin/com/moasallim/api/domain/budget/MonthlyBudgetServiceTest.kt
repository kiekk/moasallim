package com.moasallim.api.domain.budget

import com.moasallim.api.domain.budgetbook.BudgetBook
import com.moasallim.api.domain.budgetbook.BudgetBookRepository
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class MonthlyBudgetServiceTest @Autowired constructor(
    private val monthlyBudgetService: MonthlyBudgetService,
    private val budgetBookRepository: BudgetBookRepository,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookRepository.save(BudgetBook.create("테스트 가계부", null, member.id!!))
        bookId = book.id!!
    }

    @Test
    @DisplayName("월간 예산을 설정할 수 있다")
    fun setMonthlyBudget() {
        // when
        val budget = monthlyBudgetService.setMonthlyBudget(bookId, 2025, 1, 3000000)

        // then
        assertThat(budget.id).isNotNull()
        assertThat(budget.amount).isEqualTo(3000000)
        assertThat(budget.year).isEqualTo(2025)
        assertThat(budget.month).isEqualTo(1)
    }

    @Test
    @DisplayName("기존 월간 예산을 수정할 수 있다")
    fun updateMonthlyBudget() {
        // given
        monthlyBudgetService.setMonthlyBudget(bookId, 2025, 1, 3000000)

        // when
        val updated = monthlyBudgetService.setMonthlyBudget(bookId, 2025, 1, 5000000)

        // then
        assertThat(updated.amount).isEqualTo(5000000)
    }

    @Test
    @DisplayName("월간 예산을 조회할 수 있다")
    fun getMonthlyBudget() {
        // given
        monthlyBudgetService.setMonthlyBudget(bookId, 2025, 1, 3000000)

        // when
        val budget = monthlyBudgetService.getByBudgetBookIdAndYearAndMonth(bookId, 2025, 1)

        // then
        assertThat(budget).isNotNull
        assertThat(budget!!.amount).isEqualTo(3000000)
    }

    @Test
    @DisplayName("설정하지 않은 월간 예산 조회 시 null을 반환한다")
    fun getMonthlyBudgetNotSet() {
        // when
        val budget = monthlyBudgetService.getByBudgetBookIdAndYearAndMonth(bookId, 2025, 6)

        // then
        assertThat(budget).isNull()
    }

    @Test
    @DisplayName("연간 예산 목록을 조회할 수 있다")
    fun getAnnualBudgets() {
        // given
        monthlyBudgetService.setMonthlyBudget(bookId, 2025, 1, 3000000)
        monthlyBudgetService.setMonthlyBudget(bookId, 2025, 2, 3500000)
        monthlyBudgetService.setMonthlyBudget(bookId, 2025, 3, 4000000)

        // when
        val budgets = monthlyBudgetService.getAllByBudgetBookIdAndYear(bookId, 2025)

        // then
        assertThat(budgets).hasSize(3)
    }
}
