package com.moasallim.api.domain.budget

import jakarta.persistence.*

@Entity
@Table(
    name = "monthly_budgets",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "year", "month"])]
)
class MonthlyBudget(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false)
    val month: Int,

    @Column(nullable = false)
    var amount: Long,
) {

    fun updateAmount(amount: Long) {
        this.amount = amount
    }

    companion object {
        fun create(budgetBookId: Long, year: Int, month: Int, amount: Long): MonthlyBudget {
            return MonthlyBudget(
                budgetBookId = budgetBookId,
                year = year,
                month = month,
                amount = amount,
            )
        }
    }
}
