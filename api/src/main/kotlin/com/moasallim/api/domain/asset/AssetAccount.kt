package com.moasallim.api.domain.asset

import com.moasallim.api.domain.common.BaseEntity
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import jakarta.persistence.*

@Entity
@Table(name = "asset_accounts")
class AssetAccount(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false, length = 50)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var type: AssetType,

    @Column
    var ownerMemberId: Long? = null,

    @Column(nullable = false)
    var sortOrder: Int = 0,

    @Column(nullable = false)
    var isActive: Boolean = true,
) : BaseEntity() {

    /** sortOrder를 주지 않으면 기존 순서를 유지한다. */
    fun update(name: String, type: AssetType, ownerMemberId: Long?, sortOrder: Int?) {
        this.name = validName(name)
        this.type = type
        this.ownerMemberId = ownerMemberId
        this.sortOrder = sortOrder ?: this.sortOrder
    }

    fun deactivate() {
        this.isActive = false
    }

    fun clearOwner() {
        this.ownerMemberId = null
    }

    companion object {
        private const val MAX_NAME_LENGTH = 50

        fun create(budgetBookId: Long, name: String, type: AssetType, ownerMemberId: Long?): AssetAccount {
            return AssetAccount(
                budgetBookId = budgetBookId,
                name = validName(name),
                type = type,
                ownerMemberId = ownerMemberId,
            )
        }

        private fun validName(name: String): String {
            val trimmed = name.trim()
            if (trimmed.isEmpty() || trimmed.length > MAX_NAME_LENGTH) {
                throw CoreException(ErrorType.BAD_REQUEST)
            }
            return trimmed
        }
    }
}
