package com.moasallim.api.interfaces.api.budget

import com.moasallim.api.application.budget.MonthlyBudgetFacade
import com.moasallim.api.application.budget.request.MonthlyBudgetRequest
import com.moasallim.api.application.budget.response.MonthlyBudgetResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/budgets")
class MonthlyBudgetController(
    private val monthlyBudgetFacade: MonthlyBudgetFacade,
) {

    @PutMapping("/{year}/{month}")
    fun setMonthlyBudget(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable year: Int,
        @PathVariable month: Int,
        @RequestBody request: MonthlyBudgetRequest,
    ): ResponseEntity<MonthlyBudgetResponse> {
        val response = monthlyBudgetFacade.setMonthlyBudget(bookId, year, month, user.id, request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{year}/{month}")
    fun getMonthlyBudget(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable year: Int,
        @PathVariable month: Int,
    ): ResponseEntity<MonthlyBudgetResponse?> {
        val response = monthlyBudgetFacade.getMonthlyBudget(bookId, year, month, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{year}")
    fun getAnnualBudgets(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable year: Int,
    ): ResponseEntity<List<MonthlyBudgetResponse>> {
        val response = monthlyBudgetFacade.getAnnualBudgets(bookId, year, user.id)
        return ResponseEntity.ok(response)
    }
}
