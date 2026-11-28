import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getNotificationSettings, updateNotificationSettings } from '@/api/notification';
import type { NotificationSettingsUpdateRequest } from '@/types/notification';

export function useNotificationSettings(bookId: number | null) {
  return useQuery({
    queryKey: ['notificationSettings', bookId],
    queryFn: () => getNotificationSettings(bookId!),
    enabled: !!bookId,
  });
}

export function useUpdateNotificationSettings(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: NotificationSettingsUpdateRequest) => updateNotificationSettings(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notificationSettings', bookId] });
    },
  });
}
