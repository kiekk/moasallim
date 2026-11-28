package com.moasallim.api.application.utilitybill

import com.moasallim.api.application.utilitybill.request.UtilityBillCreateRequest
import com.moasallim.api.application.utilitybill.request.UtilityBillUpdateRequest
import com.moasallim.api.application.utilitybill.response.UtilityBillResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.utilitybill.UtilityBillService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class UtilityBillFacade(
    private val utilityBillService: UtilityBillService,
    private val budgetBookService: BudgetBookService,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: UtilityBillCreateRequest): UtilityBillResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val utilityBill = utilityBillService.create(
            budgetBookId = bookId,
            year = request.year,
            month = request.month,
            type = request.type,
            amount = request.amount,
            notes = request.notes,
        )
        return UtilityBillResponse.from(utilityBill)
    }

    fun getByYear(bookId: Long, memberId: Long, year: Int): List<UtilityBillResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return utilityBillService.getByBudgetBookIdAndYear(bookId, year)
            .map { UtilityBillResponse.from(it) }
    }

    fun getByYearAndMonth(bookId: Long, memberId: Long, year: Int, month: Int): List<UtilityBillResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        return utilityBillService.getByBudgetBookIdAndYearAndMonth(bookId, year, month)
            .map { UtilityBillResponse.from(it) }
    }

    @Transactional
    fun update(bookId: Long, billId: Long, memberId: Long, request: UtilityBillUpdateRequest): UtilityBillResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val utilityBill = utilityBillService.update(
            id = billId,
            amount = request.amount,
            notes = request.notes,
        )
        return UtilityBillResponse.from(utilityBill)
    }

    @Transactional
    fun delete(bookId: Long, billId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        utilityBillService.delete(billId)
    }
}
