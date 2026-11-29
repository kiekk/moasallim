package com.moasallim.api.application.unitprice

import com.moasallim.api.application.unitprice.request.UnitPriceUpsertRequest
import com.moasallim.api.application.unitprice.response.CostCalculationResponse
import com.moasallim.api.application.unitprice.response.UnitPriceResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.unitprice.UnitPriceService
import com.moasallim.api.domain.unitprice.UnitPriceType
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

@Component
@Transactional(readOnly = true)
class UnitPriceFacade(
    private val unitPriceService: UnitPriceService,
    private val budgetBookService: BudgetBookService,
) {

    fun getUnitPrices(bookId: Long, memberId: Long): List<UnitPriceResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return unitPriceService.getAllByBudgetBookId(bookId).map { UnitPriceResponse.from(it) }
    }

    @Transactional
    fun upsert(bookId: Long, memberId: Long, request: UnitPriceUpsertRequest): UnitPriceResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val unitPrice = unitPriceService.upsert(
            budgetBookId = bookId,
            type = request.type,
            pricePerUnit = request.pricePerUnit,
            unit = request.unit,
            notes = request.notes,
        )
        return UnitPriceResponse.from(unitPrice)
    }

    @Transactional
    fun delete(bookId: Long, priceId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        unitPriceService.delete(priceId)
    }

    fun calculateCost(bookId: Long, memberId: Long, type: UnitPriceType, quantity: BigDecimal): CostCalculationResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val unitPrice = unitPriceService.findByBudgetBookIdAndType(bookId, type)
            ?: throw CoreException(ErrorType.UNIT_PRICE_NOT_FOUND)
        val estimatedCost = unitPrice.pricePerUnit.multiply(quantity)
        return CostCalculationResponse(
            type = unitPrice.type.name,
            typeLabel = unitPrice.type.label,
            quantity = quantity,
            unit = unitPrice.unit,
            pricePerUnit = unitPrice.pricePerUnit,
            estimatedCost = estimatedCost,
        )
    }
}
