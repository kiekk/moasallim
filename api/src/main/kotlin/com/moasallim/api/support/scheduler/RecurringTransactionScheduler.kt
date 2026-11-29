package com.moasallim.api.support.scheduler

import com.moasallim.api.domain.recurring.RecurringTransactionService
import com.moasallim.api.domain.transaction.TransactionService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
class RecurringTransactionScheduler(
    private val recurringTransactionService: RecurringTransactionService,
    private val transactionService: TransactionService,
) {

    @Scheduled(cron = "0 0 1 * * *") // Every day at 1 AM
    @Transactional
    fun generateDailyTransactions() {
        val today = LocalDate.now()
        val dayOfMonth = today.dayOfMonth
        val activeRecurrings = recurringTransactionService.getActiveByDayOfMonth(dayOfMonth)

        activeRecurrings.forEach { recurring ->
            transactionService.create(
                budgetBookId = recurring.budgetBookId,
                categoryId = recurring.categoryId,
                memberId = recurring.memberId,
                type = recurring.type,
                amount = recurring.amount,
                description = recurring.description,
                transactionDate = today,
                paymentType = recurring.paymentType,
                paymentDetail = recurring.paymentDetail,
                accountNumber = recurring.accountNumber,
            )
        }
    }
}
