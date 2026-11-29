package com.moasallim.api.domain.recurring

interface RecurringTransactionRepository {
    fun findById(id: Long): RecurringTransaction?
    fun findAllByBudgetBookId(budgetBookId: Long): List<RecurringTransaction>
    fun findAllActiveByDayOfMonth(dayOfMonth: Int): List<RecurringTransaction>
    fun save(recurringTransaction: RecurringTransaction): RecurringTransaction
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
    fun reassignMember(fromMemberId: Long, toMemberId: Long)
}
