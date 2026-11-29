package com.moasallim.api.infrastructure.utilitybill

import com.moasallim.api.domain.utilitybill.UtilityBill
import org.springframework.data.jpa.repository.JpaRepository

interface UtilityBillJpaRepository : JpaRepository<UtilityBill, Long> {
    fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<UtilityBill>
    fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<UtilityBill>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
