package com.moasallim.api.domain.unitprice

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Service
@Transactional(readOnly = true)
class UnitPriceService(
    private val unitPriceRepository: UnitPriceRepository,
) {

    fun getById(id: Long): UnitPrice {
        return unitPriceRepository.findById(id)
            ?: throw CoreException(ErrorType.UNIT_PRICE_NOT_FOUND)
    }

    fun findByBudgetBookIdAndType(budgetBookId: Long, type: UnitPriceType): UnitPrice? {
        return unitPriceRepository.findByBudgetBookIdAndType(budgetBookId, type)
    }

    fun getAllByBudgetBookId(budgetBookId: Long): List<UnitPrice> {
        return unitPriceRepository.findAllByBudgetBookId(budgetBookId)
    }

    @Transactional
    fun upsert(
        budgetBookId: Long,
        type: UnitPriceType,
        pricePerUnit: BigDecimal,
        unit: String,
        notes: String?,
    ): UnitPrice {
        val existing = unitPriceRepository.findByBudgetBookIdAndType(budgetBookId, type)
        return if (existing != null) {
            existing.update(pricePerUnit, unit, notes)
            existing
        } else {
            val unitPrice = UnitPrice.create(
                budgetBookId = budgetBookId,
                type = type,
                pricePerUnit = pricePerUnit,
                unit = unit,
                notes = notes,
            )
            unitPriceRepository.save(unitPrice)
        }
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        unitPriceRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        unitPriceRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
