package com.moasallim.api.application.spendingoal

import com.moasallim.api.application.spendingoal.request.SpendingGoalCreateRequest
import com.moasallim.api.application.spendingoal.request.SpendingGoalUpdateRequest
import com.moasallim.api.application.spendingoal.response.SpendingGoalResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.spendingoal.SpendingGoalService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.transaction.TransactionType
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
@Transactional(readOnly = true)
class SpendingGoalFacade(
    private val spendingGoalService: SpendingGoalService,
    private val budgetBookService: BudgetBookService,
    private val categoryService: CategoryService,
    private val transactionService: TransactionService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: SpendingGoalCreateRequest): SpendingGoalResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val goal = spendingGoalService.create(
            budgetBookId = bookId,
            categoryId = request.categoryId,
            year = request.year,
            month = request.month,
            targetAmount = request.targetAmount,
            name = request.name,
        )
        val startDate = LocalDate.of(goal.year, goal.month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
        val currentAmount = computeCurrentAmount(bookId, goal.categoryId, startDate, endDate)
        val categoryName = goal.categoryId?.let { runCatching { categoryService.getById(it).name }.getOrNull() }
        return SpendingGoalResponse.from(goal, currentAmount, categoryName)
    }

    fun getGoals(bookId: Long, memberId: Long, year: Int, month: Int): List<SpendingGoalResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val goals = spendingGoalService.getAllByBudgetBookIdAndYearAndMonth(bookId, year, month)
        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
        return goals.map { goal ->
            val currentAmount = computeCurrentAmount(bookId, goal.categoryId, startDate, endDate)
            val categoryName = goal.categoryId?.let { runCatching { categoryService.getById(it).name }.getOrNull() }
            SpendingGoalResponse.from(goal, currentAmount, categoryName)
        }
    }

    @Transactional
    fun update(bookId: Long, goalId: Long, memberId: Long, request: SpendingGoalUpdateRequest): SpendingGoalResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val goal = spendingGoalService.update(goalId, request.name, request.targetAmount)
        val startDate = LocalDate.of(goal.year, goal.month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
        val currentAmount = computeCurrentAmount(bookId, goal.categoryId, startDate, endDate)
        val categoryName = goal.categoryId?.let { runCatching { categoryService.getById(it).name }.getOrNull() }
        return SpendingGoalResponse.from(goal, currentAmount, categoryName)
    }

    @Transactional
    fun delete(bookId: Long, goalId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        spendingGoalService.delete(goalId)
    }

    private fun computeCurrentAmount(bookId: Long, categoryId: Long?, startDate: LocalDate, endDate: LocalDate): Long {
        return if (categoryId == null) {
            transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
        } else {
            transactionService.sumAmountByCategory(bookId, TransactionType.EXPENSE, categoryId, startDate, endDate)
        }
    }
}
