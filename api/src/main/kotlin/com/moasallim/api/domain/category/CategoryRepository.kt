package com.moasallim.api.domain.category

interface CategoryRepository {
    fun findById(id: Long): Category?
    fun findAllByBudgetBookId(budgetBookId: Long): List<Category>
    fun findAllByBudgetBookIdAndType(budgetBookId: Long, type: CategoryType): List<Category>
    fun existsByBudgetBookIdAndNameAndType(budgetBookId: Long, name: String, type: CategoryType): Boolean
    fun save(category: Category): Category
    fun saveAll(categories: List<Category>): List<Category>
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
