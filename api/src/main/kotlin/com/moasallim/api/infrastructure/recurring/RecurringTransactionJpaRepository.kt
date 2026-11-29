package com.moasallim.api.infrastructure.recurring

import com.moasallim.api.domain.recurring.RecurringTransaction
import org.springframework.data.jpa.repository.JpaRepository

interface RecurringTransactionJpaRepository : JpaRepository<RecurringTransaction, Long> {

    fun findAllByBudgetBookId(budgetBookId: Long): List<RecurringTransaction>

    fun findAllByIsActiveTrueAndDayOfMonth(dayOfMonth: Int): List<RecurringTransaction>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
