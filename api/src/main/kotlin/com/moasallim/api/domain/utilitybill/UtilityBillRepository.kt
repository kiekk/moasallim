package com.moasallim.api.domain.utilitybill

interface UtilityBillRepository {
    fun findById(id: Long): UtilityBill?
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<UtilityBill>
    fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<UtilityBill>
    fun save(utilityBill: UtilityBill): UtilityBill
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
