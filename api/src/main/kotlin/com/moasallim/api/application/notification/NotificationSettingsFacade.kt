package com.moasallim.api.application.notification

import com.moasallim.api.application.notification.request.NotificationSettingsUpdateRequest
import com.moasallim.api.application.notification.response.NotificationSettingsResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.notification.NotificationSettingsService
import org.springframework.stereotype.Component

@Component
class NotificationSettingsFacade(
    private val budgetBookService: BudgetBookService,
    private val notificationSettingsService: NotificationSettingsService,
) {

    fun getSettings(bookId: Long, memberId: Long): NotificationSettingsResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val settings = notificationSettingsService.getOrCreate(memberId, bookId)
        return NotificationSettingsResponse.from(settings)
    }

    fun updateSettings(
        bookId: Long,
        memberId: Long,
        request: NotificationSettingsUpdateRequest,
    ): NotificationSettingsResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val settings = notificationSettingsService.update(
            memberId = memberId,
            budgetBookId = bookId,
            budgetAlertEnabled = request.budgetAlertEnabled,
            budgetAlertThreshold = request.budgetAlertThreshold,
            maintenanceReminder = request.maintenanceReminder,
            foodWasteReminder = request.foodWasteReminder,
            foodWasteReminderDay = request.foodWasteReminderDay,
        )
        return NotificationSettingsResponse.from(settings)
    }
}
