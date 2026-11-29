package com.moasallim.api.application.membersettings.response

import com.moasallim.api.domain.membersettings.MemberSettings

data class MemberSettingsResponse(
    val hasGeminiApiKey: Boolean,
    val maskedGeminiApiKey: String?,
) {
    companion object {
        fun from(settings: MemberSettings?, decryptedKey: String?): MemberSettingsResponse {
            val masked = decryptedKey?.let {
                if (it.length > 4) "${"*".repeat(it.length - 4)}${it.takeLast(4)}" else "****"
            }
            return MemberSettingsResponse(
                hasGeminiApiKey = decryptedKey != null,
                maskedGeminiApiKey = masked,
            )
        }
    }
}
