package com.moasallim.api.application.notification.response

import com.moasallim.api.domain.notification.NotificationSettings

data class NotificationSettingsResponse(
    val budgetAlertEnabled: Boolean,
    val budgetAlertThreshold: Int,
    val maintenanceReminder: Boolean,
    val foodWasteReminder: Boolean,
    val foodWasteReminderDay: String?,
) {
    companion object {
        fun from(settings: NotificationSettings): NotificationSettingsResponse {
            return NotificationSettingsResponse(
                budgetAlertEnabled = settings.budgetAlertEnabled,
                budgetAlertThreshold = settings.budgetAlertThreshold,
                maintenanceReminder = settings.maintenanceReminder,
                foodWasteReminder = settings.foodWasteReminder,
                foodWasteReminderDay = settings.foodWasteReminderDay,
            )
        }
    }
}
