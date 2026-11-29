package com.moasallim.api.application.membersettings

import com.moasallim.api.application.membersettings.request.UpdateGeminiApiKeyRequest
import com.moasallim.api.application.membersettings.response.MemberSettingsResponse
import com.moasallim.api.domain.membersettings.MemberSettingsService
import org.jasypt.encryption.StringEncryptor
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component

@Component
class MemberSettingsFacade(
    private val memberSettingsService: MemberSettingsService,
    @Qualifier("jasyptStringEncryptor") private val stringEncryptor: StringEncryptor,
) {

    fun getSettings(memberId: Long): MemberSettingsResponse {
        val settings = memberSettingsService.getByMemberId(memberId)
        val decryptedKey = settings?.geminiApiKey?.let {
            runCatching { stringEncryptor.decrypt(it) }.getOrNull()
        }
        return MemberSettingsResponse.from(settings, decryptedKey)
    }

    fun updateGeminiApiKey(memberId: Long, request: UpdateGeminiApiKeyRequest) {
        val encryptedKey = stringEncryptor.encrypt(request.geminiApiKey)
        memberSettingsService.updateGeminiApiKey(memberId, encryptedKey)
    }

    fun deleteGeminiApiKey(memberId: Long) {
        memberSettingsService.updateGeminiApiKey(memberId, null)
    }
}
