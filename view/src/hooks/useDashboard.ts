import { useQuery } from '@tanstack/react-query';
import { getDashboard } from '@/api/stats';

export function useDashboard(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['dashboard', bookId, year, month],
    queryFn: () => getDashboard(bookId!, year, month),
    enabled: !!bookId,
  });
}
