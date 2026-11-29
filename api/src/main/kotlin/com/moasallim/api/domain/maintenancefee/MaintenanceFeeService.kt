package com.moasallim.api.domain.maintenancefee

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class MaintenanceFeeService(
    private val maintenanceFeeRepository: MaintenanceFeeRepository,
) {

    fun getById(id: Long): MaintenanceFee {
        return maintenanceFeeRepository.findById(id)
            ?: throw CoreException(ErrorType.MAINTENANCE_FEE_NOT_FOUND)
    }

    fun getByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MaintenanceFee> {
        return maintenanceFeeRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    @Transactional
    fun create(
        budgetBookId: Long,
        year: Int,
        month: Int,
        amount: Long,
        paidDate: LocalDate?,
        notes: String?,
    ): MaintenanceFee {
        val fee = MaintenanceFee.create(
            budgetBookId = budgetBookId,
            year = year,
            month = month,
            amount = amount,
            paidDate = paidDate,
            notes = notes,
        )
        return maintenanceFeeRepository.save(fee)
    }

    @Transactional
    fun update(
        id: Long,
        amount: Long,
        paidDate: LocalDate?,
        notes: String?,
    ): MaintenanceFee {
        val fee = getById(id)
        fee.update(amount, paidDate, notes)
        return fee
    }

    @Transactional
    fun delete(id: Long) {
        getById(id)
        maintenanceFeeRepository.deleteById(id)
    }

    fun getAllByBudgetBookId(budgetBookId: Long): List<MaintenanceFee> {
        return maintenanceFeeRepository.findAllByBudgetBookId(budgetBookId)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        maintenanceFeeRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
