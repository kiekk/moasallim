import { useQuery } from '@tanstack/react-query';
import {
  getTopExpenses,
  getMonthlyTrend,
  getAnnualTrend,
  getDailyTrend,
  getCategoryBreakdown,
} from '@/api/stats';

export function useTopExpenses(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['topExpenses', bookId, year, month],
    queryFn: () => getTopExpenses(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useMonthlyTrend(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['monthlyTrend', bookId, year],
    queryFn: () => getMonthlyTrend(bookId!, year),
    enabled: !!bookId,
  });
}

export function useAnnualTrend(bookId: number | null, startYear: number, endYear: number) {
  return useQuery({
    queryKey: ['annualTrend', bookId, startYear, endYear],
    queryFn: () => getAnnualTrend(bookId!, startYear, endYear),
    enabled: !!bookId,
  });
}

export function useDailyTrend(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['dailyTrend', bookId, year, month],
    queryFn: () => getDailyTrend(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useCategoryBreakdown(bookId: number | null, year: number, month?: number) {
  return useQuery({
    queryKey: ['categoryBreakdown', bookId, year, month],
    queryFn: () => getCategoryBreakdown(bookId!, year, month),
    enabled: !!bookId,
  });
}
