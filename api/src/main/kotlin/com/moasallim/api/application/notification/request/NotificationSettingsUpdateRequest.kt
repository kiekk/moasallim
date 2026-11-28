package com.moasallim.api.application.notification.request

data class NotificationSettingsUpdateRequest(
    val budgetAlertEnabled: Boolean,
    val budgetAlertThreshold: Int,
    val maintenanceReminder: Boolean,
    val foodWasteReminder: Boolean,
    val foodWasteReminderDay: String?,
)
