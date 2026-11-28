package com.moasallim.api.application.export

import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.utilitybill.UtilityBillService
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
@Transactional(readOnly = true)
class ExportFacade(
    private val budgetBookService: BudgetBookService,
    private val transactionService: TransactionService,
    private val categoryService: CategoryService,
    private val maintenanceFeeService: MaintenanceFeeService,
    private val utilityBillService: UtilityBillService,
) {

    fun exportTransactionsCsv(bookId: Long, memberId: Long, year: Int, month: Int?): String {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate: LocalDate
        val endDate: LocalDate
        if (month != null) {
            startDate = LocalDate.of(year, month, 1)
            endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
        } else {
            startDate = LocalDate.of(year, 1, 1)
            endDate = LocalDate.of(year, 12, 31)
        }

        val transactions = transactionService.getByBudgetBookIdAndDateRange(bookId, startDate, endDate)
        val categories = categoryService.getAllByBudgetBookId(bookId).associateBy { it.id!! }

        val sb = StringBuilder()
        sb.append("\uFEFF") // BOM for Excel compatibility
        sb.appendLine("날짜,유형,카테고리,금액,결제수단,내용")

        transactions.sortedBy { it.transactionDate }.forEach { tx ->
            val categoryName = categories[tx.categoryId]?.name ?: ""
            val type = if (tx.type.name == "INCOME") "수입" else "지출"
            val paymentType = when (tx.paymentType?.name) {
                "CARD" -> "카드"
                "CASH" -> "현금"
                "ACCOUNT" -> "계좌이체"
                else -> ""
            }
            val description = tx.description?.replace(",", " ") ?: ""
            sb.appendLine("${tx.transactionDate},$type,$categoryName,${tx.amount},$paymentType,$description")
        }

        return sb.toString()
    }

    fun exportMaintenanceFeesCsv(bookId: Long, memberId: Long, year: Int): String {
        budgetBookService.validateMembership(bookId, memberId)

        val fees = maintenanceFeeService.getByBudgetBookIdAndYear(bookId, year)
            .associateBy { it.month }
        val utilitiesByMonth = utilityBillService.getByBudgetBookIdAndYear(bookId, year)
            .groupBy { it.month }

        val sb = StringBuilder()
        sb.append("\uFEFF") // BOM for Excel compatibility
        sb.appendLine("월,관리비,납부일,전기,가스,수도,메모")

        (1..12).forEach { month ->
            val fee = fees[month]
            val utilities = utilitiesByMonth[month]?.associateBy { it.type.name } ?: emptyMap()
            val electricity = utilities["ELECTRICITY"]?.amount ?: ""
            val gas = utilities["GAS"]?.amount ?: ""
            val water = utilities["WATER"]?.amount ?: ""
            val notes = fee?.notes?.replace(",", " ") ?: ""
            sb.appendLine("$month,${fee?.amount ?: ""},${fee?.paidDate ?: ""},$electricity,$gas,$water,$notes")
        }

        return sb.toString()
    }
}
