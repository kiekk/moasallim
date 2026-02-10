package com.moasallim.api.application.category

import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.category.request.CategoryUpdateRequest
import com.moasallim.api.application.category.response.CategoryResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.category.CategoryType
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class CategoryFacade(
    private val categoryService: CategoryService,
    private val budgetBookService: BudgetBookService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: CategoryCreateRequest): CategoryResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val category = categoryService.create(
            budgetBookId = bookId,
            name = request.name,
            type = request.type,
            icon = request.icon,
            color = request.color,
            sortOrder = request.sortOrder,
        )
        return CategoryResponse.from(category)
    }

    fun getCategories(bookId: Long, memberId: Long, type: CategoryType?): List<CategoryResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val categories = if (type != null) {
            categoryService.getAllByBudgetBookIdAndType(bookId, type)
        } else {
            categoryService.getAllByBudgetBookId(bookId)
        }
        return categories.map { CategoryResponse.from(it) }
    }

    @Transactional
    fun update(bookId: Long, categoryId: Long, memberId: Long, request: CategoryUpdateRequest): CategoryResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val category = categoryService.update(categoryId, request.name, request.icon, request.color, request.sortOrder)
        return CategoryResponse.from(category)
    }

    @Transactional
    fun deactivate(bookId: Long, categoryId: Long, memberId: Long): CategoryResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val category = categoryService.deactivate(categoryId)
        return CategoryResponse.from(category)
    }
}
