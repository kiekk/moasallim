package com.moasallim.api.interfaces.api.notification

import com.moasallim.api.application.notification.NotificationSettingsFacade
import com.moasallim.api.application.notification.request.NotificationSettingsUpdateRequest
import com.moasallim.api.application.notification.response.NotificationSettingsResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/notification-settings")
class NotificationSettingsController(
    private val notificationSettingsFacade: NotificationSettingsFacade,
) {

    @GetMapping
    fun getSettings(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<NotificationSettingsResponse> {
        val response = notificationSettingsFacade.getSettings(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @PutMapping
    fun updateSettings(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: NotificationSettingsUpdateRequest,
    ): ResponseEntity<NotificationSettingsResponse> {
        val response = notificationSettingsFacade.updateSettings(bookId, user.id, request)
        return ResponseEntity.ok(response)
    }
}
