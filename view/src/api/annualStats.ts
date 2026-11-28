import client from './client';
import type { AnnualSummaryResponse, MonthlyReportResponse } from '@/types/annualStats';

export function getAnnualSummary(bookId: number, year: number) {
  return client
    .get<AnnualSummaryResponse>(`/budget-books/${bookId}/stats/annual-summary`, { params: { year } })
    .then((r) => r.data);
}

export function getMonthlyReport(bookId: number, year: number, month: number) {
  return client
    .get<MonthlyReportResponse>(`/budget-books/${bookId}/stats/monthly-report`, { params: { year, month } })
    .then((r) => r.data);
}
