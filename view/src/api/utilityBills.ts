import client from './client';
import type { UtilityBillResponse, UtilityBillCreateRequest, UtilityBillUpdateRequest } from '@/types/utilityBill';

export function getUtilityBills(bookId: number, year: number) {
  return client.get<UtilityBillResponse[]>(`/budget-books/${bookId}/utility-bills`, { params: { year } }).then((r) => r.data);
}

export function createUtilityBill(bookId: number, req: UtilityBillCreateRequest) {
  return client.post<UtilityBillResponse>(`/budget-books/${bookId}/utility-bills`, req).then((r) => r.data);
}

export function updateUtilityBill(bookId: number, billId: number, req: UtilityBillUpdateRequest) {
  return client.patch<UtilityBillResponse>(`/budget-books/${bookId}/utility-bills/${billId}`, req).then((r) => r.data);
}

export function deleteUtilityBill(bookId: number, billId: number) {
  return client.delete(`/budget-books/${bookId}/utility-bills/${billId}`);
}
