import { useQuery } from '@tanstack/react-query';
import { getAnnualSummary, getMonthlyReport } from '@/api/annualStats';

export function useAnnualSummary(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['annualSummary', bookId, year],
    queryFn: () => getAnnualSummary(bookId!, year),
    enabled: !!bookId,
  });
}

export function useMonthlyReport(bookId: number | null, year: number, month: number | null) {
  return useQuery({
    queryKey: ['monthlyReport', bookId, year, month],
    queryFn: () => getMonthlyReport(bookId!, year, month!),
    enabled: !!bookId && !!month,
  });
}
