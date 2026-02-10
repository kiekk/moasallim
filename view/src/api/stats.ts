import client from './client';
import type {
  DashboardResponse,
  TopExpenseResponse,
  MonthlyTrendResponse,
  AnnualTrendResponse,
  DailyTrendResponse,
  CategoryBreakdownResponse,
} from '@/types/stats';
import type { TransactionResponse } from '@/types/transaction';

export function getDashboard(bookId: number, year: number, month: number) {
  return client
    .get<{ data: DashboardResponse }>(`/budget-books/${bookId}/stats/dashboard`, { params: { year, month } })
    .then((r) => r.data.data);
}

export function getTopExpenses(bookId: number, year: number, month: number, limit = 5) {
  return client
    .get<{ data: TopExpenseResponse[] }>(`/budget-books/${bookId}/stats/top-expenses`, { params: { year, month, limit } })
    .then((r) => r.data.data);
}

export function getRecentTransactions(bookId: number, limit = 10) {
  return client
    .get<{ data: TransactionResponse[] }>(`/budget-books/${bookId}/stats/recent`, { params: { limit } })
    .then((r) => r.data.data);
}

export function getMonthlyTrend(bookId: number, year: number) {
  return client
    .get<{ data: MonthlyTrendResponse }>(`/budget-books/${bookId}/stats/monthly-trend`, { params: { year } })
    .then((r) => r.data.data);
}

export function getAnnualTrend(bookId: number, startYear: number, endYear: number) {
  return client
    .get<{ data: AnnualTrendResponse }>(`/budget-books/${bookId}/stats/annual-trend`, { params: { startYear, endYear } })
    .then((r) => r.data.data);
}

export function getDailyTrend(bookId: number, year: number, month: number) {
  return client
    .get<{ data: DailyTrendResponse }>(`/budget-books/${bookId}/stats/daily-trend`, { params: { year, month } })
    .then((r) => r.data.data);
}

export function getCategoryBreakdown(bookId: number, year: number, month?: number) {
  return client
    .get<{ data: CategoryBreakdownResponse }>(`/budget-books/${bookId}/stats/category-breakdown`, {
      params: month ? { year, month } : { year },
    })
    .then((r) => r.data.data);
}
