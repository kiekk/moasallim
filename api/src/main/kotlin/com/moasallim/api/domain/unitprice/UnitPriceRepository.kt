package com.moasallim.api.domain.unitprice

interface UnitPriceRepository {
    fun findById(id: Long): UnitPrice?
    fun findByBudgetBookIdAndType(budgetBookId: Long, type: UnitPriceType): UnitPrice?
    fun findAllByBudgetBookId(budgetBookId: Long): List<UnitPrice>
    fun save(unitPrice: UnitPrice): UnitPrice
    fun deleteById(id: Long)
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
