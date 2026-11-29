package com.moasallim.api.domain.membersettings

interface MemberSettingsRepository {
    fun findByMemberId(memberId: Long): MemberSettings?
    fun save(memberSettings: MemberSettings): MemberSettings
}
