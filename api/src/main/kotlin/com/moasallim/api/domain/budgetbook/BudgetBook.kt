package com.moasallim.api.domain.budgetbook

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "budget_books")
class BudgetBook(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, length = 100)
    var name: String,

    @Column(length = 500)
    var description: String? = null,

    @Column(nullable = false)
    val ownerId: Long,

    @Column(nullable = false, unique = true, length = 20)
    var inviteCode: String = generateInviteCode(),
) : BaseEntity() {

    fun isOwnedBy(memberId: Long): Boolean = ownerId == memberId

    fun update(name: String, description: String?) {
        this.name = name
        this.description = description
    }

    fun regenerateInviteCode(): String {
        this.inviteCode = generateInviteCode()
        return this.inviteCode
    }

    companion object {
        private fun generateInviteCode(): String =
            UUID.randomUUID().toString().replace("-", "").take(12).uppercase()

        fun create(name: String, description: String?, ownerId: Long): BudgetBook {
            return BudgetBook(
                name = name,
                description = description,
                ownerId = ownerId,
            )
        }
    }
}
