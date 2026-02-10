package com.moasallim.api.domain.category

import jakarta.persistence.*

@Entity
@Table(
    name = "categories",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "name", "type"])]
)
class Category(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false, length = 50)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    val type: CategoryType,

    @Column(length = 50)
    var icon: String? = null,

    @Column(length = 7)
    var color: String? = null,

    @Column(nullable = false)
    var sortOrder: Int = 0,

    @Column(nullable = false)
    var isActive: Boolean = true,
) {

    fun update(name: String, icon: String?, color: String?, sortOrder: Int) {
        this.name = name
        this.icon = icon
        this.color = color
        this.sortOrder = sortOrder
    }

    fun deactivate() {
        this.isActive = false
    }

    companion object {
        fun create(
            budgetBookId: Long,
            name: String,
            type: CategoryType,
            icon: String? = null,
            color: String? = null,
            sortOrder: Int = 0,
        ): Category {
            return Category(
                budgetBookId = budgetBookId,
                name = name,
                type = type,
                icon = icon,
                color = color,
                sortOrder = sortOrder,
            )
        }
    }
}
