import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getMonthlyBudget, getAnnualBudgets, setMonthlyBudget } from '@/api/budgets';
import type { MonthlyBudgetRequest } from '@/types/budget';

export function useMonthlyBudget(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['monthlyBudget', bookId, year, month],
    queryFn: () => getMonthlyBudget(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useAnnualBudgets(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['annualBudgets', bookId, year],
    queryFn: () => getAnnualBudgets(bookId!, year),
    enabled: !!bookId,
  });
}

export function useSetMonthlyBudget(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ year, month, req }: { year: number; month: number; req: MonthlyBudgetRequest }) =>
      setMonthlyBudget(bookId!, year, month, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['monthlyBudget', bookId] });
      queryClient.invalidateQueries({ queryKey: ['annualBudgets', bookId] });
      queryClient.invalidateQueries({ queryKey: ['dashboard', bookId] });
    },
  });
}
