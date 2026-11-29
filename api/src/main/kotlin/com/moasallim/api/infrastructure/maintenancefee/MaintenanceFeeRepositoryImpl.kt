package com.moasallim.api.infrastructure.maintenancefee

import com.moasallim.api.domain.maintenancefee.MaintenanceFee
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class MaintenanceFeeRepositoryImpl(
    private val maintenanceFeeJpaRepository: MaintenanceFeeJpaRepository,
) : MaintenanceFeeRepository {

    override fun findById(id: Long): MaintenanceFee? {
        return maintenanceFeeJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByBudgetBookIdAndYear(budgetBookId: Long, year: Int): List<MaintenanceFee> {
        return maintenanceFeeJpaRepository.findAllByBudgetBookIdAndYear(budgetBookId, year)
    }

    override fun save(maintenanceFee: MaintenanceFee): MaintenanceFee {
        return maintenanceFeeJpaRepository.save(maintenanceFee)
    }

    override fun deleteById(id: Long) {
        maintenanceFeeJpaRepository.deleteById(id)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        maintenanceFeeJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }

    override fun findAllByBudgetBookId(budgetBookId: Long): List<MaintenanceFee> {
        return maintenanceFeeJpaRepository.findAllByBudgetBookId(budgetBookId)
    }
}
