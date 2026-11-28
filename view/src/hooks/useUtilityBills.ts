import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getUtilityBills, createUtilityBill, updateUtilityBill, deleteUtilityBill } from '@/api/utilityBills';
import type { UtilityBillCreateRequest, UtilityBillUpdateRequest } from '@/types/utilityBill';

export function useUtilityBills(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['utilityBills', bookId, year],
    queryFn: () => getUtilityBills(bookId!, year),
    enabled: !!bookId,
  });
}

export function useCreateUtilityBill(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: UtilityBillCreateRequest) => createUtilityBill(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['utilityBills', bookId] });
    },
  });
}

export function useUpdateUtilityBill(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ billId, req }: { billId: number; req: UtilityBillUpdateRequest }) =>
      updateUtilityBill(bookId!, billId, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['utilityBills', bookId] });
    },
  });
}

export function useDeleteUtilityBill(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (billId: number) => deleteUtilityBill(bookId!, billId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['utilityBills', bookId] });
    },
  });
}
