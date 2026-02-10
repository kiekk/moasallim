package com.moasallim.api.infrastructure.category

import com.moasallim.api.domain.category.Category
import com.moasallim.api.domain.category.CategoryRepository
import com.moasallim.api.domain.category.CategoryType
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class CategoryRepositoryImpl(
    private val categoryJpaRepository: CategoryJpaRepository,
) : CategoryRepository {

    override fun findById(id: Long): Category? {
        return categoryJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<Category> {
        return categoryJpaRepository.findAllByBudgetBookId(budgetBookId)
    }

    override fun findAllByBudgetBookIdAndType(budgetBookId: Long, type: CategoryType): List<Category> {
        return categoryJpaRepository.findAllByBudgetBookIdAndType(budgetBookId, type)
    }

    override fun existsByBudgetBookIdAndNameAndType(budgetBookId: Long, name: String, type: CategoryType): Boolean {
        return categoryJpaRepository.existsByBudgetBookIdAndNameAndType(budgetBookId, name, type)
    }

    override fun save(category: Category): Category {
        return categoryJpaRepository.save(category)
    }

    override fun saveAll(categories: List<Category>): List<Category> {
        return categoryJpaRepository.saveAll(categories)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        categoryJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
