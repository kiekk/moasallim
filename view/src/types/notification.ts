export interface NotificationSettingsResponse {
  budgetExceededEnabled: boolean;
  budgetExceededThreshold: number;
  maintenanceFeeReminderEnabled: boolean;
  foodWasteAlertEnabled: boolean;
  foodWasteAlertDay: number;
}

export interface NotificationSettingsUpdateRequest {
  budgetExceededEnabled: boolean;
  budgetExceededThreshold: number;
  maintenanceFeeReminderEnabled: boolean;
  foodWasteAlertEnabled: boolean;
  foodWasteAlertDay: number;
}
