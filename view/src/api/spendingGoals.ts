import client from './client';
import type {
  SpendingGoalResponse,
  SpendingGoalCreateRequest,
  SpendingGoalUpdateRequest,
} from '@/types/spendingGoal';

export function getSpendingGoals(bookId: number, year: number, month: number) {
  return client
    .get<SpendingGoalResponse[]>(`/budget-books/${bookId}/spending-goals`, { params: { year, month } })
    .then((r) => r.data);
}

export function createSpendingGoal(bookId: number, req: SpendingGoalCreateRequest) {
  return client
    .post<SpendingGoalResponse>(`/budget-books/${bookId}/spending-goals`, req)
    .then((r) => r.data);
}

export function updateSpendingGoal(bookId: number, id: number, req: SpendingGoalUpdateRequest) {
  return client
    .put<SpendingGoalResponse>(`/budget-books/${bookId}/spending-goals/${id}`, req)
    .then((r) => r.data);
}

export function deleteSpendingGoal(bookId: number, id: number) {
  return client.delete(`/budget-books/${bookId}/spending-goals/${id}`);
}
