package com.moasallim.api.interfaces.api.membersettings

import com.moasallim.api.application.membersettings.MemberSettingsFacade
import com.moasallim.api.application.membersettings.request.UpdateGeminiApiKeyRequest
import com.moasallim.api.application.membersettings.response.MemberSettingsResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/settings")
class MemberSettingsController(
    private val memberSettingsFacade: MemberSettingsFacade,
) {

    @GetMapping
    fun getSettings(
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<MemberSettingsResponse> {
        val response = memberSettingsFacade.getSettings(user.id)
        return ResponseEntity.ok(response)
    }

    @PutMapping("/gemini-api-key")
    fun updateGeminiApiKey(
        @CurrentUser user: UserPrincipal,
        @RequestBody request: UpdateGeminiApiKeyRequest,
    ): ResponseEntity<Void> {
        memberSettingsFacade.updateGeminiApiKey(user.id, request)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/gemini-api-key")
    fun deleteGeminiApiKey(
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<Void> {
        memberSettingsFacade.deleteGeminiApiKey(user.id)
        return ResponseEntity.noContent().build()
    }
}
