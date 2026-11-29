package com.moasallim.api.infrastructure.notification

import com.moasallim.api.domain.notification.NotificationSettings
import org.springframework.data.jpa.repository.JpaRepository

interface NotificationSettingsJpaRepository : JpaRepository<NotificationSettings, Long> {
    fun findByMemberIdAndBudgetBookId(memberId: Long, budgetBookId: Long): NotificationSettings?

    fun deleteAllByBudgetBookId(budgetBookId: Long)
}
