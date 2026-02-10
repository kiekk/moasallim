package com.moasallim.api.application.category.response

import com.moasallim.api.domain.category.Category

data class CategoryResponse(
    val id: Long,
    val name: String,
    val type: String,
    val icon: String?,
    val color: String?,
    val sortOrder: Int,
    val isActive: Boolean,
) {
    companion object {
        fun from(category: Category): CategoryResponse {
            return CategoryResponse(
                id = category.id!!,
                name = category.name,
                type = category.type.name,
                icon = category.icon,
                color = category.color,
                sortOrder = category.sortOrder,
                isActive = category.isActive,
            )
        }
    }
}
