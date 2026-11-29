package com.moasallim.api.infrastructure.membersettings

import com.moasallim.api.domain.membersettings.MemberSettings
import org.springframework.data.jpa.repository.JpaRepository

interface MemberSettingsJpaRepository : JpaRepository<MemberSettings, Long> {
    fun findByMemberId(memberId: Long): MemberSettings?
}
