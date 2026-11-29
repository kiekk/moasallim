package com.moasallim.api.domain.recurring

import com.moasallim.api.domain.common.BaseEntity
import com.moasallim.api.domain.transaction.PaymentType
import com.moasallim.api.domain.transaction.TransactionType
import jakarta.persistence.*

@Entity
@Table(name = "recurring_transactions")
class RecurringTransaction(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    var categoryId: Long,

    @Column(nullable = false)
    var memberId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    var type: TransactionType,

    @Column(nullable = false)
    var amount: Long,

    @Column(length = 255)
    var description: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var paymentType: PaymentType? = null,

    @Column(length = 50)
    var paymentDetail: String? = null,

    @Column(length = 50)
    var accountNumber: String? = null,

    @Column(nullable = false)
    var dayOfMonth: Int = 1,

    @Column(nullable = false)
    var isActive: Boolean = true,
) : BaseEntity() {

    fun update(
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
        dayOfMonth: Int,
    ) {
        this.categoryId = categoryId
        this.memberId = memberId
        this.type = type
        this.amount = amount
        this.description = description
        this.paymentType = paymentType
        this.paymentDetail = paymentDetail
        this.accountNumber = accountNumber
        this.dayOfMonth = dayOfMonth
    }

    fun toggleActive() {
        this.isActive = !this.isActive
    }

    companion object {
        fun create(
            budgetBookId: Long,
            categoryId: Long,
            memberId: Long,
            type: TransactionType,
            amount: Long,
            description: String?,
            paymentType: PaymentType?,
            paymentDetail: String?,
            accountNumber: String?,
            dayOfMonth: Int,
        ): RecurringTransaction {
            return RecurringTransaction(
                budgetBookId = budgetBookId,
                categoryId = categoryId,
                memberId = memberId,
                type = type,
                amount = amount,
                description = description,
                paymentType = paymentType,
                paymentDetail = paymentDetail,
                accountNumber = accountNumber,
                dayOfMonth = dayOfMonth,
            )
        }
    }
}
