package com.moasallim.api.application.stats.response

data class MaintenanceAnalysisResponse(
    val year: Int,
    val monthlyComparison: List<MonthComparison>,
) {
    data class MonthComparison(
        val month: Int,
        val currentFee: Long?,
        val previousFee: Long?,
        val changePercent: Double?,
        val currentUtilities: Map<String, Long>,
        val previousUtilities: Map<String, Long>,
    )
}
