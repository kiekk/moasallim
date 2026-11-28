package com.moasallim.api.application.stats.response

data class AnnualSummaryResponse(
    val year: Int,
    val months: List<MonthlySummary>,
    val totalIncome: Long,
    val totalExpense: Long,
    val totalSavings: Long,
    val savingsRate: Double,
) {
    data class MonthlySummary(
        val month: Int,
        val income: Long,
        val expense: Long,
        val savings: Long,
    )
}
