import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getUnitPrices, upsertUnitPrice, deleteUnitPrice } from '@/api/unitPrices';
import type { UnitPriceUpsertRequest } from '@/types/unitPrice';

export function useUnitPrices(bookId: number | null) {
  return useQuery({
    queryKey: ['unitPrices', bookId],
    queryFn: () => getUnitPrices(bookId!),
    enabled: !!bookId,
  });
}

export function useUpsertUnitPrice(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: UnitPriceUpsertRequest) => upsertUnitPrice(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['unitPrices', bookId] });
    },
  });
}

export function useDeleteUnitPrice(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => deleteUnitPrice(bookId!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['unitPrices', bookId] });
    },
  });
}
