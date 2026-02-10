import { useQuery } from '@tanstack/react-query';
import { getCategories } from '@/api/categories';

export function useCategories(bookId: number | null, type?: 'INCOME' | 'EXPENSE') {
  return useQuery({
    queryKey: ['categories', bookId, type],
    queryFn: () => getCategories(bookId!, type),
    enabled: !!bookId,
  });
}
