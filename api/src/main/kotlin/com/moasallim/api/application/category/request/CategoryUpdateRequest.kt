package com.moasallim.api.application.category.request

data class CategoryUpdateRequest(
    val name: String,
    val icon: String? = null,
    val color: String? = null,
    val sortOrder: Int = 0,
)
