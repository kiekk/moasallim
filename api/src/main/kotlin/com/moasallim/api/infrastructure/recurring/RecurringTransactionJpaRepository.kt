package com.moasallim.api.infrastructure.recurring

import com.moasallim.api.domain.recurring.RecurringTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface RecurringTransactionJpaRepository : JpaRepository<RecurringTransaction, Long> {

    fun findAllByBudgetBookId(budgetBookId: Long): List<RecurringTransaction>

    fun findAllByIsActiveTrueAndDayOfMonth(dayOfMonth: Int): List<RecurringTransaction>

    fun deleteAllByBudgetBookId(budgetBookId: Long)

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE RecurringTransaction t SET t.memberId = :toMemberId WHERE t.memberId = :fromMemberId")
    fun reassignMember(@Param("fromMemberId") fromMemberId: Long, @Param("toMemberId") toMemberId: Long): Int
}
