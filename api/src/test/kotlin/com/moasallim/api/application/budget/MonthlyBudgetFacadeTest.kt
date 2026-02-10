package com.moasallim.api.application.budget

import com.moasallim.api.application.budget.request.MonthlyBudgetRequest
import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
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

class MonthlyBudgetFacadeTest @Autowired constructor(
    private val monthlyBudgetFacade: MonthlyBudgetFacade,
    private val budgetBookFacade: BudgetBookFacade,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private lateinit var member: Member
    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookFacade.create(member.id!!, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id
    }

    @Test
    @DisplayName("월간 예산을 설정할 수 있다")
    fun setMonthlyBudget() {
        // when
        val response = monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 1, member.id!!, MonthlyBudgetRequest(3000000))

        // then
        assertThat(response.id).isNotNull()
        assertThat(response.year).isEqualTo(2025)
        assertThat(response.month).isEqualTo(1)
        assertThat(response.amount).isEqualTo(3000000)
    }

    @Test
    @DisplayName("월간 예산을 조회할 수 있다")
    fun getMonthlyBudget() {
        // given
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 1, member.id!!, MonthlyBudgetRequest(3000000))

        // when
        val response = monthlyBudgetFacade.getMonthlyBudget(bookId, 2025, 1, member.id!!)

        // then
        assertThat(response).isNotNull
        assertThat(response!!.amount).isEqualTo(3000000)
    }

    @Test
    @DisplayName("설정하지 않은 월간 예산 조회 시 null을 반환한다")
    fun getMonthlyBudgetNotSet() {
        // when
        val response = monthlyBudgetFacade.getMonthlyBudget(bookId, 2025, 6, member.id!!)

        // then
        assertThat(response).isNull()
    }

    @Test
    @DisplayName("연간 예산 목록을 조회할 수 있다")
    fun getAnnualBudgets() {
        // given
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 1, member.id!!, MonthlyBudgetRequest(3000000))
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 2, member.id!!, MonthlyBudgetRequest(3500000))
        monthlyBudgetFacade.setMonthlyBudget(bookId, 2025, 3, member.id!!, MonthlyBudgetRequest(4000000))

        // when
        val budgets = monthlyBudgetFacade.getAnnualBudgets(bookId, 2025, member.id!!)

        // then
        assertThat(budgets).hasSize(3)
    }
}
