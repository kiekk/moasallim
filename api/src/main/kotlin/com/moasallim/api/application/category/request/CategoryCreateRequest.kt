package com.moasallim.api.application.category.request

import com.moasallim.api.domain.category.CategoryType

data class CategoryCreateRequest(
    val name: String,
    val type: CategoryType,
    val icon: String? = null,
    val color: String? = null,
    val sortOrder: Int = 0,
)
