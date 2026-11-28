package com.moasallim.api.infrastructure.membersettings

import com.moasallim.api.domain.membersettings.MemberSettings
import com.moasallim.api.domain.membersettings.MemberSettingsRepository
import org.springframework.stereotype.Repository

@Repository
class MemberSettingsRepositoryImpl(
    private val memberSettingsJpaRepository: MemberSettingsJpaRepository,
) : MemberSettingsRepository {

    override fun findByMemberId(memberId: Long): MemberSettings? {
        return memberSettingsJpaRepository.findByMemberId(memberId)
    }

    override fun save(memberSettings: MemberSettings): MemberSettings {
        return memberSettingsJpaRepository.save(memberSettings)
    }
}
