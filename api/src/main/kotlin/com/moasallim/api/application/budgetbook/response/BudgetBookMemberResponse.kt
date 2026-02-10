package com.moasallim.api.application.budgetbook.response

import com.moasallim.api.domain.budgetbook.BudgetBookMember
import java.time.LocalDateTime

data class BudgetBookMemberResponse(
    val id: Long,
    val memberId: Long,
    val memberNickname: String?,
    val role: String,
    val nickname: String?,
    val joinedAt: LocalDateTime,
) {
    companion object {
        fun from(bookMember: BudgetBookMember, memberNickname: String?): BudgetBookMemberResponse {
            return BudgetBookMemberResponse(
                id = bookMember.id!!,
                memberId = bookMember.memberId,
                memberNickname = memberNickname,
                role = bookMember.role.name,
                nickname = bookMember.nickname,
                joinedAt = bookMember.joinedAt,
            )
        }
    }
}
