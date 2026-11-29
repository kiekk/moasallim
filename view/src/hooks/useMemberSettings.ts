import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getSettings, updateGeminiApiKey, deleteGeminiApiKey } from '@/api/memberSettings';
import type { UpdateGeminiApiKeyRequest } from '@/types/memberSettings';

export function useMemberSettings() {
  return useQuery({
    queryKey: ['memberSettings'],
    queryFn: getSettings,
  });
}

export function useUpdateGeminiApiKey() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: UpdateGeminiApiKeyRequest) => updateGeminiApiKey(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['memberSettings'] });
    },
  });
}

export function useDeleteGeminiApiKey() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: deleteGeminiApiKey,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['memberSettings'] });
    },
  });
}
