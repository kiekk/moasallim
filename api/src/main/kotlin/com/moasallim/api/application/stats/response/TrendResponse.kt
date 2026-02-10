package com.moasallim.api.application.stats.response

data class MonthlyTrendResponse(
    val items: List<MonthlyTrendItem>,
) {
    data class MonthlyTrendItem(
        val year: Int,
        val month: Int,
        val totalIncome: Long,
        val totalExpense: Long,
    )
}

data class AnnualTrendResponse(
    val items: List<AnnualTrendItem>,
) {
    data class AnnualTrendItem(
        val year: Int,
        val totalIncome: Long,
        val totalExpense: Long,
    )
}

data class DailyTrendResponse(
    val items: List<DailyTrendItem>,
) {
    data class DailyTrendItem(
        val day: Int,
        val totalIncome: Long,
        val totalExpense: Long,
    )
}
