package com.moasallim.api.domain.category

object DefaultCategories {

    private val EXPENSE_CATEGORIES = listOf(
        Triple("식비", CategoryType.EXPENSE, "utensils"),
        Triple("교통비", CategoryType.EXPENSE, "car"),
        Triple("주거비", CategoryType.EXPENSE, "home"),
        Triple("통신비", CategoryType.EXPENSE, "smartphone"),
        Triple("의류/미용", CategoryType.EXPENSE, "shirt"),
        Triple("의료/건강", CategoryType.EXPENSE, "heart-pulse"),
        Triple("교육", CategoryType.EXPENSE, "graduation-cap"),
        Triple("문화/여가", CategoryType.EXPENSE, "film"),
        Triple("경조사", CategoryType.EXPENSE, "gift"),
        Triple("기타지출", CategoryType.EXPENSE, "circle-ellipsis"),
    )

    private val INCOME_CATEGORIES = listOf(
        Triple("급여", CategoryType.INCOME, "wallet"),
        Triple("부수입", CategoryType.INCOME, "briefcase"),
        Triple("용돈", CategoryType.INCOME, "hand-coins"),
        Triple("이자/배당", CategoryType.INCOME, "trending-up"),
        Triple("기타수입", CategoryType.INCOME, "circle-plus"),
    )

    fun all(): List<Triple<String, CategoryType, String>> = EXPENSE_CATEGORIES + INCOME_CATEGORIES
}
