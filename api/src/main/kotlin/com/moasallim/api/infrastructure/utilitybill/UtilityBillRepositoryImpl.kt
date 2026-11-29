package com.moasallim.api.infrastructure.utilitybill

import com.moasallim.api.domain.utilitybill.UtilityBill
import com.moasallim.api.domain.utilitybill.UtilityBillRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class UtilityBillRepositoryImpl(
    private val utilityBillJpaRepository: UtilityBillJpaRepository,
) : UtilityBillRepository {

    override fun findById(id: Long): UtilityBill? {
        return utilityBillJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<UtilityBill> {
        return utilityBillJpaRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    override fun findAllByBudgetBookIdAndYearAndMonth(budgetBookId: Long, year: Int, month: Int): List<UtilityBill> {
        return utilityBillJpaRepository.findAllByBudgetBookIdAndYearAndMonth(budgetBookId, year, month)
    }

    override fun save(utilityBill: UtilityBill): UtilityBill {
        return utilityBillJpaRepository.save(utilityBill)
    }

    override fun deleteById(id: Long) {
        utilityBillJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        utilityBillJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
