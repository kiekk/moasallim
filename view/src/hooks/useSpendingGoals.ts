import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  getSpendingGoals,
  createSpendingGoal,
  updateSpendingGoal,
  deleteSpendingGoal,
} from '@/api/spendingGoals';
import type { SpendingGoalCreateRequest, SpendingGoalUpdateRequest } from '@/types/spendingGoal';

export function useSpendingGoals(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['spendingGoals', bookId, year, month],
    queryFn: () => getSpendingGoals(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useCreateSpendingGoal(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: SpendingGoalCreateRequest) => createSpendingGoal(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spendingGoals', bookId] });
    },
  });
}

export function useUpdateSpendingGoal(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, req }: { id: number; req: SpendingGoalUpdateRequest }) =>
      updateSpendingGoal(bookId!, id, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spendingGoals', bookId] });
    },
  });
}

export function useDeleteSpendingGoal(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => deleteSpendingGoal(bookId!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spendingGoals', bookId] });
    },
  });
}
