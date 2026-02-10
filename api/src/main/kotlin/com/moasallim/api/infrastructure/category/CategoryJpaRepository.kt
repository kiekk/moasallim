package com.moasallim.api.infrastructure.category

import com.moasallim.api.domain.category.Category
import com.moasallim.api.domain.category.CategoryType
import org.springframework.data.jpa.repository.JpaRepository

interface CategoryJpaRepository : JpaRepository<Category, Long> {
    fun findAllByBudgetBookId(budgetBookId: Long): List<Category>
    fun findAllByBudgetBookIdAndType(budgetBookId: Long, type: CategoryType): List<Category>
    fun existsByBudgetBookIdAndNameAndType(budgetBookId: Long, name: String, type: CategoryType): Boolean
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
