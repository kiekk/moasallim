package com.moasallim.api.domain.utilitybill

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class UtilityBillService(
    private val utilityBillRepository: UtilityBillRepository,
) {

    fun getById(id: Long): UtilityBill {
        return utilityBillRepository.findById(id)
            ?: throw CoreException(ErrorType.UTILITY_BILL_NOT_FOUND)
    }

    fun getByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<UtilityBill> {
        return utilityBillRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    fun getByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<UtilityBill> {
        return utilityBillRepository.findAllByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        year: Int,
        month: Int,
        type: UtilityBillType,
        amount: Long,
        notes: String?,
    ): UtilityBill {
        val utilityBill = UtilityBill.create(
            budgetBookId = budgetBookId,
            year = year,
            month = month,
            type = type,
            amount = amount,
            notes = notes,
        )
        return utilityBillRepository.save(utilityBill)
    }

    @Transactional
    fun update(id: Long, amount: Long, notes: String?): UtilityBill {
        val utilityBill = getById(id)
        utilityBill.update(amount, notes)
        return utilityBill
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        utilityBillRepository.deleteById(id)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        utilityBillRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
