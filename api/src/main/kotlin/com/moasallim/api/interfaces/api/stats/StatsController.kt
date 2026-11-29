package com.moasallim.api.interfaces.api.stats

import com.moasallim.api.application.stats.StatsFacade
import com.moasallim.api.application.stats.response.*
import com.moasallim.api.application.transaction.response.TransactionResponse
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/stats")
class StatsController(
    private val statsFacade: StatsFacade,
) {

    @GetMapping("/dashboard")
    fun getDashboard(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<DashboardResponse> {
        val response = statsFacade.getDashboard(bookId, year, month, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/top-expenses")
    fun getTopExpenses(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
        @RequestParam(defaultValue = "5") limit: Int,
    ): ResponseEntity<List<TopExpenseResponse>> {
        val response = statsFacade.getTopExpenses(bookId, year, month, limit, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/recent")
    fun getRecentTransactions(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam(required = false) type: TransactionType?,
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(required = false) memberId: Long?,
        @RequestParam(defaultValue = "10") limit: Int,
    ): ResponseEntity<List<TransactionResponse>> {
        val response = statsFacade.getRecentTransactions(bookId, user.id, type, categoryId, memberId, limit)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/monthly-trend")
    fun getMonthlyTrend(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
    ): ResponseEntity<MonthlyTrendResponse> {
        val response = statsFacade.getMonthlyTrend(bookId, year, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/annual-trend")
    fun getAnnualTrend(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam startYear: Int,
        @RequestParam endYear: Int,
    ): ResponseEntity<AnnualTrendResponse> {
        val response = statsFacade.getAnnualTrend(bookId, startYear, endYear, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/daily-trend")
    fun getDailyTrend(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<DailyTrendResponse> {
        val response = statsFacade.getDailyTrend(bookId, year, month, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/category-breakdown")
    fun getCategoryBreakdown(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam(required = false) month: Int?,
    ): ResponseEntity<CategoryBreakdownResponse> {
        val response = statsFacade.getCategoryBreakdown(bookId, year, month, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/annual-summary")
    fun getAnnualSummary(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
    ): ResponseEntity<AnnualSummaryResponse> {
        val response = statsFacade.getAnnualSummary(bookId, year, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/maintenance-analysis")
    fun getMaintenanceAnalysis(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
    ): ResponseEntity<MaintenanceAnalysisResponse> {
        val response = statsFacade.getMaintenanceAnalysis(bookId, year, user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/monthly-report")
    fun getMonthlyReport(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<MonthlyReportResponse> {
        val response = statsFacade.getMonthlyReport(bookId, user.id, year, month)
        return ResponseEntity.ok(response)
    }
}
