package com.moasallim.api.interfaces.api.budget

import com.moasallim.api.application.budget.request.MonthlyBudgetRequest
import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class MonthlyBudgetControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
) : E2ETest() {

    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val book = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id
    }

    @Test
    @DisplayName("월간 예산을 설정할 수 있다")
    fun setMonthlyBudget() {
        performPut("/api/v1/budget-books/$bookId/budgets/2025/1", MonthlyBudgetRequest(3000000))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.year").value(2025))
            .andExpect(jsonPath("$.data.month").value(1))
            .andExpect(jsonPath("$.data.amount").value(3000000))
    }

    @Test
    @DisplayName("월간 예산을 조회할 수 있다")
    fun getMonthlyBudget() {
        // given
        performPut("/api/v1/budget-books/$bookId/budgets/2025/1", MonthlyBudgetRequest(3000000))

        // when & then
        performGet("/api/v1/budget-books/$bookId/budgets/2025/1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.amount").value(3000000))
    }

    @Test
    @DisplayName("설정하지 않은 월간 예산 조회 시 null을 반환한다")
    fun getMonthlyBudgetNotSet() {
        performGet("/api/v1/budget-books/$bookId/budgets/2025/6")
            .andExpect(status().isOk)
    }

    @Test
    @DisplayName("연간 예산 목록을 조회할 수 있다")
    fun getAnnualBudgets() {
        // given
        performPut("/api/v1/budget-books/$bookId/budgets/2025/1", MonthlyBudgetRequest(3000000))
        performPut("/api/v1/budget-books/$bookId/budgets/2025/2", MonthlyBudgetRequest(3500000))

        // when & then
        performGet("/api/v1/budget-books/$bookId/budgets/2025")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(2))
    }
}
