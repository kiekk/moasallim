package com.moasallim.api.domain.budgetbook

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "budget_book_members",
    uniqueConstraints = [UniqueConstraint(columnNames = ["budget_book_id", "member_id"])]
)
class BudgetBookMember(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    val memberId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val role: BudgetBookMemberRole,

    @Column(length = 50)
    var nickname: String? = null,

    @Column(nullable = false)
    val joinedAt: LocalDateTime = LocalDateTime.now(),
) {

    fun isOwner(): Boolean = role == BudgetBookMemberRole.OWNER

    companion object {
        fun createOwner(budgetBookId: Long, memberId: Long, nickname: String?): BudgetBookMember {
            return BudgetBookMember(
                budgetBookId = budgetBookId,
                memberId = memberId,
                role = BudgetBookMemberRole.OWNER,
                nickname = nickname,
            )
        }

        fun createMember(budgetBookId: Long, memberId: Long, nickname: String?): BudgetBookMember {
            return BudgetBookMember(
                budgetBookId = budgetBookId,
                memberId = memberId,
                role = BudgetBookMemberRole.MEMBER,
                nickname = nickname,
            )
        }
    }
}
