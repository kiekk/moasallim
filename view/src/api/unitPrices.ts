import client from './client';
import type { UnitPriceResponse, UnitPriceUpsertRequest } from '@/types/unitPrice';

export function getUnitPrices(bookId: number) {
  return client
    .get<UnitPriceResponse[]>(`/budget-books/${bookId}/unit-prices`)
    .then((r) => r.data);
}

export function upsertUnitPrice(bookId: number, req: UnitPriceUpsertRequest) {
  return client
    .put<UnitPriceResponse>(`/budget-books/${bookId}/unit-prices`, req)
    .then((r) => r.data);
}

export function deleteUnitPrice(bookId: number, id: number) {
  return client.delete(`/budget-books/${bookId}/unit-prices/${id}`);
}
