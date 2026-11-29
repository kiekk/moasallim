package com.moasallim.api.application.stats

import com.moasallim.api.application.stats.response.*
import com.moasallim.api.application.transaction.response.TransactionResponse
import com.moasallim.api.domain.ai.AiAdvisorService
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.budget.MonthlyBudgetService
import com.moasallim.api.domain.category.CategoryService
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeService
import com.moasallim.api.domain.membersettings.MemberSettingsService
import com.moasallim.api.domain.transaction.TransactionService
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.domain.utilitybill.UtilityBillService
import org.jasypt.encryption.StringEncryptor
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Component
@Transactional(readOnly = true)
class StatsFacade(
    private val transactionService: TransactionService,
    private val monthlyBudgetService: MonthlyBudgetService,
    private val budgetBookService: BudgetBookService,
    private val categoryService: CategoryService,
    private val maintenanceFeeService: MaintenanceFeeService,
    private val utilityBillService: UtilityBillService,
    private val aiAdvisorService: AiAdvisorService,
    private val memberSettingsService: MemberSettingsService,
    @Qualifier("jasyptStringEncryptor") private val stringEncryptor: StringEncryptor,
) {

    fun getDashboard(bookId: Long, year: Int, month: Int, memberId: Long): DashboardResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())

        val totalIncome = transactionService.sumAmount(bookId, TransactionType.INCOME, startDate, endDate)
        val totalExpense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
        val balance = totalIncome - totalExpense

        val budget = monthlyBudgetService.getByBudgetBookIdAndYearAndMonth(bookId, year, month)
        val budgetAmount = budget?.amount ?: 0L
        val usagePercent = if (budgetAmount > 0) {
            (totalExpense.toDouble() / budgetAmount * 100).let { Math.round(it * 100) / 100.0 }
        } else 0.0

        // Previous month comparison
        val prevStartDate = startDate.minusMonths(1)
        val prevEndDate = prevStartDate.withDayOfMonth(prevStartDate.lengthOfMonth())
        val prevIncome = transactionService.sumAmount(bookId, TransactionType.INCOME, prevStartDate, prevEndDate)
        val prevExpense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, prevStartDate, prevEndDate)
        val prevBalance = prevIncome - prevExpense

        val changePercent = if (prevBalance != 0L) {
            ((balance - prevBalance).toDouble() / Math.abs(prevBalance) * 100).let { Math.round(it * 100) / 100.0 }
        } else 0.0

        val direction = when {
            balance > prevBalance -> "UP"
            balance < prevBalance -> "DOWN"
            else -> "FLAT"
        }

        return DashboardResponse(
            budget = DashboardResponse.BudgetUsage(
                amount = budgetAmount,
                usedAmount = totalExpense,
                usagePercent = usagePercent,
            ),
            summary = DashboardResponse.MonthlySummary(
                totalIncome = totalIncome,
                totalExpense = totalExpense,
                balance = balance,
            ),
            comparison = DashboardResponse.MonthComparison(
                previousBalance = prevBalance,
                currentBalance = balance,
                changePercent = changePercent,
                direction = direction,
            ),
        )
    }

    fun getTopExpenses(bookId: Long, year: Int, month: Int, limit: Int, memberId: Long): List<TopExpenseResponse> {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())

        val transactions = transactionService.getByBudgetBookIdAndDateRange(bookId, startDate, endDate)
            .filter { it.type == TransactionType.EXPENSE }
            .sortedByDescending { it.amount }
            .take(limit)

        return transactions.map { tx ->
            val category = try { categoryService.getById(tx.categoryId) } catch (_: Exception) { null }
            val bookMember = try { budgetBookService.getBudgetBookMemberById(tx.memberId) } catch (_: Exception) { null }
            TopExpenseResponse(
                id = tx.id!!,
                categoryName = category?.name,
                memberNickname = bookMember?.nickname,
                amount = tx.amount,
                description = tx.description,
                transactionDate = tx.transactionDate,
            )
        }
    }

    fun getRecentTransactions(
        bookId: Long,
        memberId: Long,
        type: TransactionType?,
        categoryId: Long?,
        filterMemberId: Long?,
        limit: Int,
    ): List<TransactionResponse> {
        budgetBookService.validateMembership(bookId, memberId)

        val pageable = PageRequest.of(0, limit)
        val page = transactionService.getByBudgetBookIdWithFilters(
            budgetBookId = bookId,
            startDate = null,
            endDate = null,
            type = type,
            categoryId = categoryId,
            memberId = filterMemberId,
            pageable = pageable,
        )

        return page.content.map { tx ->
            val category = try { categoryService.getById(tx.categoryId) } catch (_: Exception) { null }
            val bookMember = try { budgetBookService.getBudgetBookMemberById(tx.memberId) } catch (_: Exception) { null }
            TransactionResponse.from(tx, category?.name, bookMember?.nickname)
        }
    }

    fun getMonthlyTrend(bookId: Long, year: Int, memberId: Long): MonthlyTrendResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val items = (1..12).map { month ->
            val startDate = LocalDate.of(year, month, 1)
            val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
            val income = transactionService.sumAmount(bookId, TransactionType.INCOME, startDate, endDate)
            val expense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
            MonthlyTrendResponse.MonthlyTrendItem(
                year = year,
                month = month,
                totalIncome = income,
                totalExpense = expense,
            )
        }

        return MonthlyTrendResponse(items = items)
    }

    fun getAnnualTrend(bookId: Long, startYear: Int, endYear: Int, memberId: Long): AnnualTrendResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val items = (startYear..endYear).map { year ->
            val startDate = LocalDate.of(year, 1, 1)
            val endDate = LocalDate.of(year, 12, 31)
            val income = transactionService.sumAmount(bookId, TransactionType.INCOME, startDate, endDate)
            val expense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
            AnnualTrendResponse.AnnualTrendItem(
                year = year,
                totalIncome = income,
                totalExpense = expense,
            )
        }

        return AnnualTrendResponse(items = items)
    }

    fun getDailyTrend(bookId: Long, year: Int, month: Int, memberId: Long): DailyTrendResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate = LocalDate.of(year, month, 1)
        val daysInMonth = startDate.lengthOfMonth()

        val transactions = transactionService.getByBudgetBookIdAndDateRange(
            bookId, startDate, startDate.withDayOfMonth(daysInMonth)
        )

        val items = (1..daysInMonth).map { day ->
            val dayTransactions = transactions.filter { it.transactionDate.dayOfMonth == day }
            DailyTrendResponse.DailyTrendItem(
                day = day,
                totalIncome = dayTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                totalExpense = dayTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
            )
        }

        return DailyTrendResponse(items = items)
    }

    fun getCategoryBreakdown(bookId: Long, year: Int, month: Int?, memberId: Long): CategoryBreakdownResponse {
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
        val categories = categoryService.getAllByBudgetBookId(bookId)
        val categoryMap = categories.associateBy { it.id!! }

        // 비율은 같은 종류(수입끼리, 지출끼리) 안에서 계산한다. 수입을 섞으면 지출 비율이 작게 나온다.
        val totalByType = transactions.groupBy { it.type }.mapValues { (_, txList) -> txList.sumOf { it.amount } }

        val grouped = transactions.groupBy { it.categoryId }
        val items = grouped.map { (catId, txList) ->
            val category = categoryMap[catId]
            val amount = txList.sumOf { it.amount }
            val totalAmount = totalByType[txList.first().type] ?: 0L
            val percentage = if (totalAmount > 0) {
                (amount.toDouble() / totalAmount * 100).let { Math.round(it * 100) / 100.0 }
            } else 0.0

            CategoryBreakdownResponse.CategoryBreakdownItem(
                categoryId = catId,
                categoryName = category?.name ?: "Unknown",
                type = category?.type?.name ?: "UNKNOWN",
                totalAmount = amount,
                percentage = percentage,
            )
        }.sortedByDescending { it.totalAmount }

        return CategoryBreakdownResponse(items = items)
    }

    fun getAnnualSummary(bookId: Long, year: Int, memberId: Long): AnnualSummaryResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val months = (1..12).map { month ->
            val startDate = LocalDate.of(year, month, 1)
            val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())
            val income = transactionService.sumAmount(bookId, TransactionType.INCOME, startDate, endDate)
            val expense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
            AnnualSummaryResponse.MonthlySummary(
                month = month,
                income = income,
                expense = expense,
                savings = income - expense,
            )
        }

        val totalIncome = months.sumOf { it.income }
        val totalExpense = months.sumOf { it.expense }
        val totalSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0) {
            Math.round(totalSavings.toDouble() / totalIncome * 100 * 100) / 100.0
        } else 0.0

        return AnnualSummaryResponse(
            year = year,
            months = months,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalSavings = totalSavings,
            savingsRate = savingsRate,
        )
    }

    fun getMaintenanceAnalysis(bookId: Long, year: Int, memberId: Long): MaintenanceAnalysisResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val currentFees = maintenanceFeeService.getByBudgetBookIdAndYear(bookId, year)
            .associateBy { it.month }
        val previousFees = maintenanceFeeService.getByBudgetBookIdAndYear(bookId, year - 1)
            .associateBy { it.month }

        val currentUtilities = utilityBillService.getByBudgetBookIdAndYear(bookId, year)
            .groupBy { it.month }
        val previousUtilities = utilityBillService.getByBudgetBookIdAndYear(bookId, year - 1)
            .groupBy { it.month }

        val monthlyComparison = (1..12).map { month ->
            val currentFee = currentFees[month]?.amount
            val previousFee = previousFees[month]?.amount
            val changePercent = if (previousFee != null && previousFee != 0L && currentFee != null) {
                Math.round((currentFee - previousFee).toDouble() / previousFee * 100 * 100) / 100.0
            } else null

            val currentUtil = currentUtilities[month]?.associate { it.type.name to it.amount } ?: emptyMap()
            val previousUtil = previousUtilities[month]?.associate { it.type.name to it.amount } ?: emptyMap()

            MaintenanceAnalysisResponse.MonthComparison(
                month = month,
                currentFee = currentFee,
                previousFee = previousFee,
                changePercent = changePercent,
                currentUtilities = currentUtil,
                previousUtilities = previousUtil,
            )
        }

        return MaintenanceAnalysisResponse(
            year = year,
            monthlyComparison = monthlyComparison,
        )
    }

    fun getMonthlyReport(bookId: Long, memberId: Long, year: Int, month: Int): MonthlyReportResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.withDayOfMonth(startDate.lengthOfMonth())

        val totalIncome = transactionService.sumAmount(bookId, TransactionType.INCOME, startDate, endDate)
        val totalExpense = transactionService.sumAmount(bookId, TransactionType.EXPENSE, startDate, endDate)
        val savings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0) {
            Math.round(savings.toDouble() / totalIncome * 100 * 100) / 100.0
        } else 0.0

        // Top 5 categories by expense
        val transactions = transactionService.getByBudgetBookIdAndDateRange(bookId, startDate, endDate)
        val categories = categoryService.getAllByBudgetBookId(bookId)
        val categoryMap = categories.associateBy { it.id!! }

        val expenseTransactions = transactions.filter { it.type == TransactionType.EXPENSE }
        val categoryTotals = expenseTransactions
            .groupBy { it.categoryId }
            .map { (catId, txList) ->
                val catName = categoryMap[catId]?.name ?: "기타"
                catId to Pair(catName, txList.sumOf { it.amount })
            }
            .sortedByDescending { it.second.second }
            .take(5)

        val topCategories = categoryTotals.map { (_, pair) ->
            val (catName, amount) = pair
            val percent = if (totalExpense > 0) {
                Math.round(amount.toDouble() / totalExpense * 100 * 100) / 100.0
            } else 0.0
            MonthlyReportResponse.CategorySummary(name = catName, amount = amount, percent = percent)
        }

        val summary = buildSummaryText(year, month, totalIncome, totalExpense, savings, savingsRate, topCategories)

        // Optional AI analysis
        val aiAnalysis = runCatching {
            val settings = memberSettingsService.getByMemberId(memberId)
            val encryptedKey = settings?.geminiApiKey
            val decryptedKey = encryptedKey?.let {
                runCatching { stringEncryptor.decrypt(it) }.getOrNull()
            }
            aiAdvisorService.getFinancialAdvice(summary, decryptedKey)
        }.getOrNull()

        return MonthlyReportResponse(
            year = year,
            month = month,
            summary = summary,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            savings = savings,
            savingsRate = savingsRate,
            topCategories = topCategories,
            aiAnalysis = aiAnalysis,
        )
    }

    private fun buildSummaryText(
        year: Int,
        month: Int,
        totalIncome: Long,
        totalExpense: Long,
        savings: Long,
        savingsRate: Double,
        topCategories: List<MonthlyReportResponse.CategorySummary>,
    ): String {
        val categoryText = topCategories.joinToString(", ") { "${it.name}: ${it.amount}원 (${it.percent}%)" }
        return "${year}년 ${month}월 월간 리포트: 총 수입 ${totalIncome}원, 총 지출 ${totalExpense}원, 저축 ${savings}원 (저축률 ${savingsRate}%). " +
            "주요 지출 카테고리: $categoryText"
    }
}
