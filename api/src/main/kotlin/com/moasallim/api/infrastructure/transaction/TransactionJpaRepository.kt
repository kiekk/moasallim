package com.moasallim.api.infrastructure.transaction

import com.moasallim.api.domain.transaction.Transaction
import com.moasallim.api.domain.transaction.TransactionType
import java.time.LocalDate
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface TransactionJpaRepository : JpaRepository<Transaction, Long> {

    fun findAllByBudgetBookId(budgetBookId: Long, pageable: Pageable): Page<Transaction>

    @Query(
        value = """
        SELECT * FROM transactions t
        WHERE t.budget_book_id = :budgetBookId
        AND (CAST(:startDate AS DATE) IS NULL OR t.transaction_date >= CAST(:startDate AS DATE))
        AND (CAST(:endDate AS DATE) IS NULL OR t.transaction_date <= CAST(:endDate AS DATE))
        AND (CAST(:type AS VARCHAR) IS NULL OR t.type = CAST(:type AS VARCHAR))
        AND (CAST(:categoryId AS BIGINT) IS NULL OR t.category_id = CAST(:categoryId AS BIGINT))
        AND (CAST(:memberId AS BIGINT) IS NULL OR t.member_id = CAST(:memberId AS BIGINT))
        ORDER BY t.transaction_date DESC, t.id DESC
        """,
        countQuery = """
        SELECT COUNT(*) FROM transactions t
        WHERE t.budget_book_id = :budgetBookId
        AND (CAST(:startDate AS DATE) IS NULL OR t.transaction_date >= CAST(:startDate AS DATE))
        AND (CAST(:endDate AS DATE) IS NULL OR t.transaction_date <= CAST(:endDate AS DATE))
        AND (CAST(:type AS VARCHAR) IS NULL OR t.type = CAST(:type AS VARCHAR))
        AND (CAST(:categoryId AS BIGINT) IS NULL OR t.category_id = CAST(:categoryId AS BIGINT))
        AND (CAST(:memberId AS BIGINT) IS NULL OR t.member_id = CAST(:memberId AS BIGINT))
        """,
        nativeQuery = true,
    )
    fun findAllByFilters(
        @Param("budgetBookId") budgetBookId: Long,
        @Param("startDate") startDate: LocalDate?,
        @Param("endDate") endDate: LocalDate?,
        @Param("type") type: String?,
        @Param("categoryId") categoryId: Long?,
        @Param("memberId") memberId: Long?,
        pageable: Pageable,
    ): Page<Transaction>

    fun findAllByBudgetBookIdAndTransactionDateBetween(
        budgetBookId: Long,
        startDate: LocalDate,
        endDate: LocalDate,
    ): List<Transaction>

    @Query(
        """
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.budgetBookId = :budgetBookId
        AND t.type = :type
        AND t.transactionDate >= :startDate
        AND t.transactionDate <= :endDate
        """
    )
    fun sumAmountByBudgetBookIdAndTypeAndDateRange(
        @Param("budgetBookId") budgetBookId: Long,
        @Param("type") type: TransactionType,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
    ): Long

    @Query(
        """
        SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t
        WHERE t.budgetBookId = :budgetBookId
        AND t.type = :type
        AND t.categoryId = :categoryId
        AND t.transactionDate >= :startDate
        AND t.transactionDate <= :endDate
        """
    )
    fun sumAmountByBudgetBookIdAndTypeAndCategoryAndDateRange(
        @Param("budgetBookId") budgetBookId: Long,
        @Param("type") type: TransactionType,
        @Param("categoryId") categoryId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
    ): Long

    fun deleteAllByBudgetBookId(budgetBookId: Long)

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Transaction t SET t.memberId = :toMemberId WHERE t.memberId = :fromMemberId")
    fun reassignMember(@Param("fromMemberId") fromMemberId: Long, @Param("toMemberId") toMemberId: Long): Int
}
