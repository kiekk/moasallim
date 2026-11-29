package com.moasallim.api.domain.membersettings

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class MemberSettingsService(
    private val memberSettingsRepository: MemberSettingsRepository,
) {

    fun getByMemberId(memberId: Long): MemberSettings? {
        return memberSettingsRepository.findByMemberId(memberId)
    }

    @Transactional
    fun getOrCreate(memberId: Long): MemberSettings {
        return memberSettingsRepository.findByMemberId(memberId)
            ?: memberSettingsRepository.save(MemberSettings.create(memberId))
    }

    @Transactional
    fun updateGeminiApiKey(memberId: Long, apiKey: String?) {
        val settings = getOrCreate(memberId)
        settings.updateGeminiApiKey(apiKey)
        memberSettingsRepository.save(settings)
    }
}
