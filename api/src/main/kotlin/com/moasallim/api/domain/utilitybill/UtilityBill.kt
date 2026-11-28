package com.moasallim.api.domain.utilitybill

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*

@Entity
@Table(
    name = "utility_bills",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "year", "month", "type"])]
)
class UtilityBill(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false)
    val month: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val type: UtilityBillType,

    @Column(nullable = false)
    var amount: Long,

    @Column(length = 500)
    var notes: String? = null,
) : BaseEntity() {

    fun update(amount: Long, notes: String?) {
        this.amount = amount
        this.notes = notes
    }

    companion object {
        fun create(
            budgetBookId: Long,
            year: Int,
            month: Int,
            type: UtilityBillType,
            amount: Long,
            notes: String?,
        ): UtilityBill {
            return UtilityBill(
                budgetBookId = budgetBookId,
                year = year,
                month = month,
                type = type,
                amount = amount,
                notes = notes,
            )
        }
    }
}
