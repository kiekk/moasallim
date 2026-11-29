import client from './client';
import type {
  TransactionResponse,
  TransactionPageResponse,
  TransactionCreateRequest,
  TransactionUpdateRequest,
  TransactionListParams,
} from '@/types/transaction';

export function getTransactions(bookId: number, params?: TransactionListParams) {
  return client
    .get<TransactionPageResponse>(`/budget-books/${bookId}/transactions`, { params })
    .then((r) => r.data);
}

export function getTransaction(bookId: number, txId: number) {
  return client
    .get<TransactionResponse>(`/budget-books/${bookId}/transactions/${txId}`)
    .then((r) => r.data);
}

export function createTransaction(bookId: number, req: TransactionCreateRequest) {
  return client
    .post<TransactionResponse>(`/budget-books/${bookId}/transactions`, req)
    .then((r) => r.data);
}

export function updateTransaction(bookId: number, txId: number, req: TransactionUpdateRequest) {
  return client
    .patch<TransactionResponse>(`/budget-books/${bookId}/transactions/${txId}`, req)
    .then((r) => r.data);
}

export function deleteTransaction(bookId: number, txId: number) {
  return client.delete(`/budget-books/${bookId}/transactions/${txId}`);
}
