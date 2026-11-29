package com.moasallim.api.domain.maintenancefee

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(
    name = "maintenance_fees",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "year", "month"])]
)
class MaintenanceFee(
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

    @Column
    var paidDate: LocalDate? = null,

    @Column(length = 500)
    var notes: String? = null,
) : BaseEntity() {

    fun update(
        amount: Long,
        paidDate: LocalDate?,
        notes: String?,
    ) {
        this.amount = amount
        this.paidDate = paidDate
        this.notes = notes
    }

    companion object {
        fun create(
            budgetBookId: Long,
            year: Int,
            month: Int,
            amount: Long,
            paidDate: LocalDate?,
            notes: String?,
        ): MaintenanceFee {
            return MaintenanceFee(
                budgetBookId = budgetBookId,
                year = year,
                month = month,
                amount = amount,
                paidDate = paidDate,
                notes = notes,
            )
        }
    }
}
