package com.moasallim.api.application.stats.response

data class DashboardResponse(
    val budget: BudgetUsage,
    val summary: MonthlySummary,
    val comparison: MonthComparison,
) {
    data class BudgetUsage(
        val amount: Long,
        val usedAmount: Long,
        val usagePercent: Double,
    )

    data class MonthlySummary(
        val totalIncome: Long,
        val totalExpense: Long,
        val balance: Long,
    )

    data class MonthComparison(
        val previousBalance: Long,
        val currentBalance: Long,
        val changePercent: Double,
        val direction: String,
    )
}
