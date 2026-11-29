package com.moasallim.api.domain.notification

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class NotificationSettingsService(
    private val notificationSettingsRepository: NotificationSettingsRepository,
) {

    @Transactional
    fun getOrCreate(memberId: Long, budgetBookId: Long): NotificationSettings {
        return notificationSettingsRepository.findByMemberIdAndBudgetBookId(memberId, budgetBookId)
            ?: notificationSettingsRepository.save(NotificationSettings.createDefault(memberId, budgetBookId))
    }

    @Transactional
    fun update(
        memberId: Long,
        budgetBookId: Long,
        budgetAlertEnabled: Boolean,
        budgetAlertThreshold: Int,
        maintenanceReminder: Boolean,
        foodWasteReminder: Boolean,
        foodWasteReminderDay: String?,
    ): NotificationSettings {
        val settings = getOrCreate(memberId, budgetBookId)
        settings.update(
            budgetAlertEnabled = budgetAlertEnabled,
            budgetAlertThreshold = budgetAlertThreshold,
            maintenanceReminder = maintenanceReminder,
            foodWasteReminder = foodWasteReminder,
            foodWasteReminderDay = foodWasteReminderDay,
        )
        return notificationSettingsRepository.save(settings)
    }

    @Transactional
    fun deleteAllByBudgetBookId(budgetBookId: Long) {
        notificationSettingsRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
