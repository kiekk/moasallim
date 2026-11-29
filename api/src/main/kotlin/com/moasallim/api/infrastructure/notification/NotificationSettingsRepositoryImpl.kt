package com.moasallim.api.infrastructure.notification

import com.moasallim.api.domain.notification.NotificationSettings
import com.moasallim.api.domain.notification.NotificationSettingsRepository
import org.springframework.stereotype.Repository

@Repository
class NotificationSettingsRepositoryImpl(
    private val notificationSettingsJpaRepository: NotificationSettingsJpaRepository,
) : NotificationSettingsRepository {

    override fun findByMemberIdAndBudgetBookId(memberId: Long, budgetBookId: Long): NotificationSettings? {
        return notificationSettingsJpaRepository.findByMemberIdAndBudgetBookId(memberId, budgetBookId)
    }

    override fun save(notificationSettings: NotificationSettings): NotificationSettings {
        return notificationSettingsJpaRepository.save(notificationSettings)
    }

    override fun deleteAllByBudgetBookId(budgetBookId: Long) {
        notificationSettingsJpaRepository.deleteAllByBudgetBookId(budgetBookId)
    }
}
