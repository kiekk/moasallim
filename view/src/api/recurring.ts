import client from './client';
import type {
  RecurringTransactionResponse,
  RecurringTransactionCreateRequest,
  RecurringTransactionUpdateRequest,
} from '@/types/recurring';

export function getRecurringTransactions(bookId: number) {
  return client
    .get<RecurringTransactionResponse[]>(`/budget-books/${bookId}/recurring-transactions`)
    .then((r) => r.data);
}

export function createRecurringTransaction(bookId: number, req: RecurringTransactionCreateRequest) {
  return client
    .post<RecurringTransactionResponse>(`/budget-books/${bookId}/recurring-transactions`, req)
    .then((r) => r.data);
}

export function updateRecurringTransaction(bookId: number, id: number, req: RecurringTransactionUpdateRequest) {
  return client
    .put<RecurringTransactionResponse>(`/budget-books/${bookId}/recurring-transactions/${id}`, req)
    .then((r) => r.data);
}

export function deleteRecurringTransaction(bookId: number, id: number) {
  return client.delete(`/budget-books/${bookId}/recurring-transactions/${id}`);
}

export function toggleRecurringTransaction(bookId: number, id: number) {
  return client
    .patch<RecurringTransactionResponse>(`/budget-books/${bookId}/recurring-transactions/${id}/toggle`)
    .then((r) => r.data);
}
