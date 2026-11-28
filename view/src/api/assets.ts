import client from './client';
import type {
  AssetAccountRequest,
  AssetAccountResponse,
  AssetBalanceResponse,
  AssetSummaryResponse,
  AssetTrendResponse,
} from '@/types/asset';

export function getAssetSummary(bookId: number, year: number, month: number) {
  return client
    .get<AssetSummaryResponse>(`/budget-books/${bookId}/assets/summary`, { params: { year, month } })
    .then((r) => r.data);
}

export function getAssetTrend(bookId: number, year: number, month: number) {
  return client
    .get<AssetTrendResponse[]>(`/budget-books/${bookId}/assets/trend`, { params: { year, month } })
    .then((r) => r.data);
}

export function createAsset(bookId: number, req: AssetAccountRequest) {
  return client.post<AssetAccountResponse>(`/budget-books/${bookId}/assets`, req).then((r) => r.data);
}

export function updateAsset(bookId: number, assetId: number, req: AssetAccountRequest) {
  return client
    .patch<AssetAccountResponse>(`/budget-books/${bookId}/assets/${assetId}`, req)
    .then((r) => r.data);
}

export function deleteAsset(bookId: number, assetId: number) {
  return client.delete(`/budget-books/${bookId}/assets/${assetId}`).then(() => undefined);
}

export function setAssetBalance(bookId: number, assetId: number, year: number, month: number, amount: number) {
  return client
    .put<AssetBalanceResponse>(`/budget-books/${bookId}/assets/${assetId}/balances/${year}/${month}`, { amount })
    .then((r) => r.data);
}
