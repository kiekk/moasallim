import client from './client';
import type { MonthlyBudgetResponse, MonthlyBudgetRequest } from '@/types/budget';

export function getMonthlyBudget(bookId: number, year: number, month: number) {
  return client
    .get<MonthlyBudgetResponse | null>(`/budget-books/${bookId}/budgets/${year}/${month}`)
    .then((r) => r.data);
}

export function getAnnualBudgets(bookId: number, year: number) {
  return client
    .get<MonthlyBudgetResponse[]>(`/budget-books/${bookId}/budgets/${year}`)
    .then((r) => r.data);
}

export function setMonthlyBudget(bookId: number, year: number, month: number, req: MonthlyBudgetRequest) {
  return client
    .put<MonthlyBudgetResponse>(`/budget-books/${bookId}/budgets/${year}/${month}`, req)
    .then((r) => r.data);
}
