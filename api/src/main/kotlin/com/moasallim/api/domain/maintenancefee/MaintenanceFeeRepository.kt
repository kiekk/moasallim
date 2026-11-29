package com.moasallim.api.domain.maintenancefee

interface MaintenanceFeeRepository {
    fun findById(id: Long): MaintenanceFee?
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MaintenanceFee>
    fun save(maintenanceFee: MaintenanceFee): MaintenanceFee
    fun deleteById(id: Long)
    fun findAllByBudgetBookId(budgetBookId: Long): List<MaintenanceFee>
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
