package com.moasallim.api.domain.foodwaste

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(
    name = "food_waste_records",
    indexes = [Index(name = "idx_food_waste_records_book_date", columnList = "budget_book_id, record_date")]
)
class FoodWasteRecord(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    var recordDate: LocalDate,

    @Column(nullable = false, precision = 6, scale = 2)
    var weight: BigDecimal,

    @Column(length = 500)
    var notes: String? = null,
) : BaseEntity() {

    fun update(
        recordDate: LocalDate,
        weight: BigDecimal,
        notes: String?,
    ) {
        this.recordDate = recordDate
        this.weight = weight
        this.notes = notes
    }

    companion object {
        fun create(
            budgetBookId: Long,
            recordDate: LocalDate,
            weight: BigDecimal,
            notes: String?,
        ): FoodWasteRecord {
            return FoodWasteRecord(
                budgetBookId = budgetBookId,
                recordDate = recordDate,
                weight = weight,
                notes = notes,
            )
        }
    }
}
