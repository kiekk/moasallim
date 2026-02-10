import { useQuery } from '@tanstack/react-query';
import { getMembers } from '@/api/budgetBooks';

export function useMembers(bookId: number | null) {
  return useQuery({
    queryKey: ['members', bookId],
    queryFn: () => getMembers(bookId!),
    enabled: !!bookId,
  });
}
