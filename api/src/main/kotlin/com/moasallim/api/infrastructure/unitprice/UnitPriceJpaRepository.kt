package com.moasallim.api.infrastructure.unitprice

import com.moasallim.api.domain.unitprice.UnitPrice
import com.moasallim.api.domain.unitprice.UnitPriceType
import org.springframework.data.jpa.repository.JpaRepository

interface UnitPriceJpaRepository : JpaRepository<UnitPrice, Long> {
    fun findByBudgetBookIdAndType(budgetBookId: Long, type: UnitPriceType): UnitPrice?
    fun findAllByBudgetBookId(budgetBookId: Long): List<UnitPrice>

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
