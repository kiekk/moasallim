import client from './client';
import type { NotificationSettingsResponse, NotificationSettingsUpdateRequest } from '@/types/notification';

export function getNotificationSettings(bookId: number) {
  return client
    .get<NotificationSettingsResponse>(`/budget-books/${bookId}/notification-settings`)
    .then((r) => r.data);
}

export function updateNotificationSettings(bookId: number, req: NotificationSettingsUpdateRequest) {
  return client
    .put<NotificationSettingsResponse>(`/budget-books/${bookId}/notification-settings`, req)
    .then((r) => r.data);
}
