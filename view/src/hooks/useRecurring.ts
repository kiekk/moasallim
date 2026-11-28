import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  getRecurringTransactions,
  createRecurringTransaction,
  updateRecurringTransaction,
  deleteRecurringTransaction,
  toggleRecurringTransaction,
} from '@/api/recurring';
import type {
  RecurringTransactionCreateRequest,
  RecurringTransactionUpdateRequest,
} from '@/types/recurring';

export function useRecurringTransactions(bookId: number | null) {
  return useQuery({
    queryKey: ['recurring', bookId],
    queryFn: () => getRecurringTransactions(bookId!),
    enabled: !!bookId,
  });
}

export function useCreateRecurring(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: RecurringTransactionCreateRequest) => createRecurringTransaction(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recurring', bookId] });
    },
  });
}

export function useUpdateRecurring(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, req }: { id: number; req: RecurringTransactionUpdateRequest }) =>
      updateRecurringTransaction(bookId!, id, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recurring', bookId] });
    },
  });
}

export function useDeleteRecurring(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => deleteRecurringTransaction(bookId!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recurring', bookId] });
    },
  });
}

export function useToggleRecurring(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => toggleRecurringTransaction(bookId!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['recurring', bookId] });
    },
  });
}
