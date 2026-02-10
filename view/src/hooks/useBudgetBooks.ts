import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  getBudgetBooks,
  createBudgetBook,
  generateInviteCode,
} from '@/api/budgetBooks';
import type { BudgetBookCreateRequest } from '@/types/budgetBook';

export function useBudgetBooks() {
  return useQuery({
    queryKey: ['budgetBooks'],
    queryFn: getBudgetBooks,
  });
}

export function useCreateBudgetBook() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: BudgetBookCreateRequest) => createBudgetBook(req),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['budgetBooks'] }),
  });
}

export function useGenerateInviteCode(bookId: number) {
  return useMutation({
    mutationFn: () => generateInviteCode(bookId),
  });
}
