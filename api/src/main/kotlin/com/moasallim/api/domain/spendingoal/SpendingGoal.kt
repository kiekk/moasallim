package com.moasallim.api.domain.spendingoal

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*

@Entity
@Table(
    name = "spending_goals",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "year", "month", "category_id"])]
)
class SpendingGoal(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column
    var categoryId: Long? = null,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false)
    val month: Int,

    @Column(nullable = false)
    var targetAmount: Long,

    @Column(nullable = false, length = 100)
    var name: String,
) : BaseEntity() {

    fun update(name: String, targetAmount: Long) {
        this.name = name
        this.targetAmount = targetAmount
    }

    companion object {
        fun create(
            budgetBookId: Long,
            categoryId: Long?,
            year: Int,
            month: Int,
            targetAmount: Long,
            name: String,
        ): SpendingGoal {
            return SpendingGoal(
                budgetBookId = budgetBookId,
                categoryId = categoryId,
                year = year,
                month = month,
                targetAmount = targetAmount,
                name = name,
            )
        }
    }
}
