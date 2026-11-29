package com.moasallim.api.application.stats.response

data class MonthlyReportResponse(
    val year: Int,
    val month: Int,
    val summary: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val savings: Long,
    val savingsRate: Double,
    val topCategories: List<CategorySummary>,
    val aiAnalysis: String?,
) {
    data class CategorySummary(
        val name: String,
        val amount: Long,
        val percent: Double,
    )
}
