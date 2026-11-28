package com.moasallim.api.domain.category

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CategoryService(
    private val categoryRepository: CategoryRepository,
) {

    fun getById(id: Long): Category {
        return categoryRepository.findById(id)
            ?: throw CoreException(ErrorType.CATEGORY_NOT_FOUND)
    }

    fun getAllByBudgetBookId(budgetBookId: Long): List<Category> {
        return categoryRepository.findAllByBudgetBookId(budgetBookId).sortedWith(DISPLAY_ORDER)
    }

    fun getAllByBudgetBookIdAndType(budgetBookId: Long, type: CategoryType): List<Category> {
        return categoryRepository.findAllByBudgetBookIdAndType(budgetBookId, type).sortedWith(DISPLAY_ORDER)
    }

    @Transactional
    fun create(budgetBookId: Long, name: String, type: CategoryType, icon: String?, color: String?, sortOrder: Int): Category {
        if (categoryRepository.existsByBudgetBookIdAndNameAndType(budgetBookId, name, type)) {
            throw CoreException(ErrorType.CATEGORY_ALREADY_EXISTS)
        }
        val category = Category.create(budgetBookId, name, type, icon, color, sortOrder)
        return categoryRepository.save(category)
    }

    @Transactional
    fun update(id: Long, name: String, icon: String?, color: String?, sortOrder: Int): Category {
        val category = getById(id)
        category.update(name, icon, color, sortOrder)
        return category
    }

    @Transactional
    fun deactivate(id: Long): Category {
        val category = getById(id)
        category.deactivate()
        return category
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        categoryRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    @Transactional
    fun createDefaultCategories(budgetBookId: Long) {
        val defaults = DefaultCategories.all()
        val categories = defaults.mapIndexed { index, (name, type, icon) ->
            Category.create(
                budgetBookId = budgetBookId,
                name = name,
                type = type,
                icon = icon,
                sortOrder = index,
            )
        }
        categoryRepository.saveAll(categories)
    }

    companion object {
        private val DISPLAY_ORDER = compareBy<Category>({ it.sortOrder }, { it.id })
    }
}
