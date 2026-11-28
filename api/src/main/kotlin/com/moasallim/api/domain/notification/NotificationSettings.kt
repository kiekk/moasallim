package com.moasallim.api.domain.notification

import com.moasallim.api.domain.common.BaseEntity
import jakarta.persistence.*

@Entity
@Table(
    name = "notification_settings",
    uniqueConstraints = [UniqueConstraint(columnNames = ["member_id", "budget_book_id"])]
)
class NotificationSettings(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val memberId: Long,

    @Column(nullable = false)
    val budgetBookId: Long,

    @Column(nullable = false)
    var budgetAlertEnabled: Boolean = true,

    @Column(nullable = false)
    var budgetAlertThreshold: Int = 80,

    @Column(nullable = false)
    var maintenanceReminder: Boolean = true,

    @Column(nullable = false)
    var foodWasteReminder: Boolean = false,

    @Column(length = 20)
    var foodWasteReminderDay: String? = null,
) : BaseEntity() {

    fun update(
        budgetAlertEnabled: Boolean,
        budgetAlertThreshold: Int,
        maintenanceReminder: Boolean,
        foodWasteReminder: Boolean,
        foodWasteReminderDay: String?,
    ) {
        this.budgetAlertEnabled = budgetAlertEnabled
        this.budgetAlertThreshold = budgetAlertThreshold
        this.maintenanceReminder = maintenanceReminder
        this.foodWasteReminder = foodWasteReminder
        this.foodWasteReminderDay = foodWasteReminderDay
    }

    companion object {
        fun createDefault(memberId: Long, budgetBookId: Long): NotificationSettings {
            return NotificationSettings(
                memberId = memberId,
                budgetBookId = budgetBookId,
            )
        }
    }
}
