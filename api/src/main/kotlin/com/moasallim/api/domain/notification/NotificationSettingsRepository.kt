package com.moasallim.api.domain.notification

interface NotificationSettingsRepository {
    fun findByMemberIdAndBudgetBookId(memberId: Long, budgetBookId: Long): NotificationSettings?
    fun save(notificationSettings: NotificationSettings): NotificationSettings
    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
