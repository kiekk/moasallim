package com.moasallim.api.application.stats.response

data class CategoryBreakdownResponse(
    val items: List<CategoryBreakdownItem>,
) {
    data class CategoryBreakdownItem(
        val categoryId: Long,
        val categoryName: String,
        val type: String,
        val totalAmount: Long,
        val percentage: Double,
    )
}
