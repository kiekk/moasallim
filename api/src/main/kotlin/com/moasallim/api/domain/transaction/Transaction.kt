package com.moasallim.api.domain.transaction

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*
import java.time.LocalDate

@Entity
@Table(
    name = "transactions",
    indexes = [Index(name = "idx_transactions_book_date", columnList = "budget_book_id, transaction_date")]
)
class Transaction(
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

    @Column(nullable = false)
    var transactionDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var paymentType: PaymentType? = null,

    @Column(length = 50)
    var paymentDetail: String? = null,

    @Column(length = 50)
    var accountNumber: String? = null,
) : BaseEntity() {

    fun update(
        categoryId: Long,
        memberId: Long,
        type: TransactionType,
        amount: Long,
        description: String?,
        transactionDate: LocalDate,
        paymentType: PaymentType?,
        paymentDetail: String?,
        accountNumber: String?,
    ) {
        this.categoryId = categoryId
        this.memberId = memberId
        this.type = type
        this.amount = amount
        this.description = description
        this.transactionDate = transactionDate
        this.paymentType = paymentType
        this.paymentDetail = paymentDetail
        this.accountNumber = accountNumber
    }

    companion object {
        fun create(
            budgetBookId: Long,
            categoryId: Long,
            memberId: Long,
            type: TransactionType,
            amount: Long,
            description: String?,
            transactionDate: LocalDate,
            paymentType: PaymentType?,
            paymentDetail: String?,
            accountNumber: String?,
        ): Transaction {
            return Transaction(
                budgetBookId = budgetBookId,
                categoryId = categoryId,
                memberId = memberId,
                type = type,
                amount = amount,
                description = description,
                transactionDate = transactionDate,
                paymentType = paymentType,
                paymentDetail = paymentDetail,
                accountNumber = accountNumber,
            )
        }
    }
}
