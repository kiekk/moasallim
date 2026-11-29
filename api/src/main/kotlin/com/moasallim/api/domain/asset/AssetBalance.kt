package com.moasallim.api.domain.asset

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import jakarta.persistence.*
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime

@Entity
@EntityListeners(AuditingEntityListener::class)
@Table(
    name = "asset_balances",
    uniqueConstraints = [UniqueConstraint(columnNames = ["asset_account_id", "year", "month"])]
)
class AssetBalance(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val assetAccountId: Long,

    @Column(nullable = false)
    val year: Int,

    @Column(nullable = false)
    val month: Int,

    @Column(nullable = false)
    var amount: Long,
) {

    @LastModifiedDate
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
        protected set

    fun updateAmount(amount: Long) {
        this.amount = validAmount(amount)
    }

    companion object {
        fun create(assetAccountId: Long, year: Int, month: Int, amount: Long): AssetBalance {
            if (month !in 1..12) throw CoreException(ErrorType.BAD_REQUEST)
            return AssetBalance(
                assetAccountId = assetAccountId,
                year = year,
                month = month,
                amount = validAmount(amount),
            )
        }

        private fun validAmount(amount: Long): Long {
            if (amount < 0) throw CoreException(ErrorType.BAD_REQUEST)
            return amount
        }
    }
}
