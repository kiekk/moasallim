package com.moasallim.api.infrastructure.maintenancefee

import com.moasallim.api.domain.maintenancefee.MaintenanceFee
import org.springframework.data.jpa.repository.JpaRepository

interface MaintenanceFeeJpaRepository : JpaRepository<MaintenanceFee, Long> {
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MaintenanceFee>

    fun findAllByBudgetBookId(budgetBookId: Long): List<MaintenanceFee>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
