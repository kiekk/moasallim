package com.moasallim.api.domain.membersettings

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*

@Entity
@Table(name = "member_settings")
class MemberSettings(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false, unique = true)
    val memberId: Long,

    @Column(length = 500)
    var geminiApiKey: String? = null,
) : BaseEntity() {

    fun updateGeminiApiKey(apiKey: String?) {
        this.geminiApiKey = apiKey
    }

    companion object {
        fun create(memberId: Long): MemberSettings {
            return MemberSettings(memberId = memberId)
        }
    }
}
