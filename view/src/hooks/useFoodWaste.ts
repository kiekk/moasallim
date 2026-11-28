import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getFoodWasteRecords, getFoodWasteStats, getFoodWasteYearlyStats, createFoodWaste, updateFoodWaste, deleteFoodWaste } from '@/api/foodWaste';
import type { FoodWasteCreateRequest, FoodWasteUpdateRequest } from '@/types/foodWaste';

export function useFoodWasteRecords(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['foodWaste', bookId, year, month],
    queryFn: () => getFoodWasteRecords(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useFoodWasteStats(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['foodWasteStats', bookId, year, month],
    queryFn: () => getFoodWasteStats(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useFoodWasteYearlyStats(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['foodWasteYearlyStats', bookId, year],
    queryFn: () => getFoodWasteYearlyStats(bookId!, year),
    enabled: !!bookId,
  });
}

export function useCreateFoodWaste(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: FoodWasteCreateRequest) => createFoodWaste(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['foodWaste', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteStats', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteYearlyStats', bookId] });
    },
  });
}

export function useUpdateFoodWaste(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ recordId, req }: { recordId: number; req: FoodWasteUpdateRequest }) =>
      updateFoodWaste(bookId!, recordId, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['foodWaste', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteStats', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteYearlyStats', bookId] });
    },
  });
}

export function useDeleteFoodWaste(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (recordId: number) => deleteFoodWaste(bookId!, recordId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['foodWaste', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteStats', bookId] });
      queryClient.invalidateQueries({ queryKey: ['foodWasteYearlyStats', bookId] });
    },
  });
}
