package com.moasallim.api.infrastructure.unitprice

import com.moasallim.api.domain.unitprice.UnitPrice
import com.moasallim.api.domain.unitprice.UnitPriceRepository
import com.moasallim.api.domain.unitprice.UnitPriceType
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class UnitPriceRepositoryImpl(
    private val unitPriceJpaRepository: UnitPriceJpaRepository,
) : UnitPriceRepository {

    override fun findById(id: Long): UnitPrice? {
        return unitPriceJpaRepository.findByIdOrNull(id)
    }

    override fun findByBudgetBookIdAndType(budgetBookId: Long, type: UnitPriceType): UnitPrice? {
        return unitPriceJpaRepository.findByBudgetBookIdAndType(budgetBookId, type)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<UnitPrice> {
        return unitPriceJpaRepository.findAllByBudgetBookId(budgetBookId)
    }

    override fun save(unitPrice: UnitPrice): UnitPrice {
        return unitPriceJpaRepository.save(unitPrice)
    }

    override fun deleteById(id: Long) {
        unitPriceJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        unitPriceJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
