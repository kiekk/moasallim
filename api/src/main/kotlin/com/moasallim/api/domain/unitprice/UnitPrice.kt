package com.moasallim.api.domain.unitprice

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(
    name = "unit_prices",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "type"])]
)
class UnitPrice(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val type: UnitPriceType,

    @Column(nullable = false, precision = 10, scale = 2)
    var pricePerUnit: BigDecimal,

    @Column(nullable = false, length = 20)
    var unit: String,

    @Column(length = 255)
    var notes: String? = null,
) : BaseEntity() {

    fun update(pricePerUnit: BigDecimal, unit: String, notes: String?) {
        this.pricePerUnit = pricePerUnit
        this.unit = unit
        this.notes = notes
    }

    companion object {
        fun create(
            budgetBookId: Long,
            type: UnitPriceType,
            pricePerUnit: BigDecimal,
            unit: String,
            notes: String?,
        ): UnitPrice {
            return UnitPrice(
                budgetBookId = budgetBookId,
                type = type,
                pricePerUnit = pricePerUnit,
                unit = unit,
                notes = notes,
            )
        }
    }
}
