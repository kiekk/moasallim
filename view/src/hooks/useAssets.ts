import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  getAssetSummary,
  getAssetTrend,
  createAsset,
  updateAsset,
  deleteAsset,
  setAssetBalance,
} from '@/api/assets';
import type { AssetAccountRequest } from '@/types/asset';

export function useAssetSummary(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['assetSummary', bookId, year, month],
    queryFn: () => getAssetSummary(bookId!, year, month),
    enabled: !!bookId,
  });
}

export function useAssetTrend(bookId: number | null, year: number, month: number) {
  return useQuery({
    queryKey: ['assetTrend', bookId, year, month],
    queryFn: () => getAssetTrend(bookId!, year, month),
    enabled: !!bookId,
  });
}

function useInvalidateAssets(bookId: number | null) {
  const queryClient = useQueryClient();
  return () => {
    queryClient.invalidateQueries({ queryKey: ['assetSummary', bookId] });
    queryClient.invalidateQueries({ queryKey: ['assetTrend', bookId] });
  };
}

export function useCreateAsset(bookId: number | null) {
  const invalidate = useInvalidateAssets(bookId);
  return useMutation({
    mutationFn: (req: AssetAccountRequest) => createAsset(bookId!, req),
    onSuccess: invalidate,
  });
}

export function useUpdateAsset(bookId: number | null) {
  const invalidate = useInvalidateAssets(bookId);
  return useMutation({
    mutationFn: ({ assetId, req }: { assetId: number; req: AssetAccountRequest }) =>
      updateAsset(bookId!, assetId, req),
    onSuccess: invalidate,
  });
}

export function useDeleteAsset(bookId: number | null) {
  const invalidate = useInvalidateAssets(bookId);
  return useMutation({
    mutationFn: (assetId: number) => deleteAsset(bookId!, assetId),
    onSuccess: invalidate,
  });
}

export function useSetAssetBalance(bookId: number | null) {
  const invalidate = useInvalidateAssets(bookId);
  return useMutation({
    mutationFn: ({ assetId, year, month, amount }: { assetId: number; year: number; month: number; amount: number }) =>
      setAssetBalance(bookId!, assetId, year, month, amount),
    onSuccess: invalidate,
  });
}
