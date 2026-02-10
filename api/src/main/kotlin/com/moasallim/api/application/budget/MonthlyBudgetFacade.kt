package com.moasallim.api.application.budget

import com.moasallim.api.application.budget.request.MonthlyBudgetRequest
import com.moasallim.api.application.budget.response.MonthlyBudgetResponse
import com.moasallim.api.domain.budget.MonthlyBudgetService
import com.moasallim.api.domain.budgetbook.BudgetBookService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class MonthlyBudgetFacade(
    private val monthlyBudgetService: MonthlyBudgetService,
    private val budgetBookService: BudgetBookService,
) {

    @Transactional
    fun setMonthlyBudget(bookId: Long, year: Int, month: Int, memberId: Long, request: MonthlyBudgetRequest): MonthlyBudgetResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val budget = monthlyBudgetService.setMonthlyBudget(bookId, year, month, request.amount)
        return MonthlyBudgetResponse.from(budget)
    }

    fun getMonthlyBudget(bookId: Long, year: Int, month: Int, memberId: Long): MonthlyBudgetResponse? {
        budgetBookService.validateMembership(bookId, memberId)
        val budget = monthlyBudgetService.getByBudgetBookIdAndYearAndMonth(bookId, year, month) ?: return null
        return MonthlyBudgetResponse.from(budget)
    }

    fun getAnnualBudgets(bookId: Long, year: Int, memberId: Long): List<MonthlyBudgetResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return monthlyBudgetService.getAllByBudgetBookIdAndYear(bookId, year)
            .map { MonthlyBudgetResponse.from(it) }
    }
}
