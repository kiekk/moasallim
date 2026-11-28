import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getMaintenanceFees, createMaintenanceFee, updateMaintenanceFee, deleteMaintenanceFee, uploadAttachment, deleteAttachment } from '@/api/maintenanceFees';
import type { MaintenanceFeeCreateRequest, MaintenanceFeeUpdateRequest } from '@/types/maintenanceFee';

export function useMaintenanceFees(bookId: number | null, year: number) {
  return useQuery({
    queryKey: ['maintenanceFees', bookId, year],
    queryFn: () => getMaintenanceFees(bookId!, year),
    enabled: !!bookId,
  });
}

export function useCreateMaintenanceFee(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: MaintenanceFeeCreateRequest) => createMaintenanceFee(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceFees', bookId] });
    },
  });
}

export function useUpdateMaintenanceFee(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ feeId, req }: { feeId: number; req: MaintenanceFeeUpdateRequest }) =>
      updateMaintenanceFee(bookId!, feeId, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceFees', bookId] });
    },
  });
}

export function useDeleteMaintenanceFee(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (feeId: number) => deleteMaintenanceFee(bookId!, feeId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceFees', bookId] });
    },
  });
}

export function useUploadAttachment(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ feeId, file }: { feeId: number; file: File }) =>
      uploadAttachment(bookId!, feeId, file),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceFees', bookId] });
    },
  });
}

export function useDeleteAttachment(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ feeId, attachmentId }: { feeId: number; attachmentId: number }) =>
      deleteAttachment(bookId!, feeId, attachmentId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['maintenanceFees', bookId] });
    },
  });
}
