import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getTransactions, createTransaction, updateTransaction, deleteTransaction } from '@/api/transactions';
import type { TransactionCreateRequest, TransactionUpdateRequest, TransactionListParams } from '@/types/transaction';

export function useTransactions(bookId: number | null, params?: TransactionListParams) {
  return useQuery({
    queryKey: ['transactions', bookId, params],
    queryFn: () => getTransactions(bookId!, params),
    enabled: !!bookId,
  });
}

export function useCreateTransaction(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: TransactionCreateRequest) => createTransaction(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dashboard', bookId] });
      queryClient.invalidateQueries({ queryKey: ['topExpenses', bookId] });
      queryClient.invalidateQueries({ queryKey: ['categoryBreakdown', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dailyTrend', bookId] });
    },
  });
}

export function useUpdateTransaction(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ txId, req }: { txId: number; req: TransactionUpdateRequest }) =>
      updateTransaction(bookId!, txId, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dashboard', bookId] });
      queryClient.invalidateQueries({ queryKey: ['topExpenses', bookId] });
      queryClient.invalidateQueries({ queryKey: ['categoryBreakdown', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dailyTrend', bookId] });
    },
  });
}

export function useDeleteTransaction(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (txId: number) => deleteTransaction(bookId!, txId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['transactions', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dashboard', bookId] });
      queryClient.invalidateQueries({ queryKey: ['topExpenses', bookId] });
      queryClient.invalidateQueries({ queryKey: ['categoryBreakdown', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dailyTrend', bookId] });
    },
  });
}
