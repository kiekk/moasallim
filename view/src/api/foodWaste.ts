import client from './client';
import type { FoodWasteResponse, FoodWasteStatsResponse, FoodWasteMonthlyStatsResponse, FoodWasteCreateRequest, FoodWasteUpdateRequest } from '@/types/foodWaste';

export function getFoodWasteRecords(bookId: number, year: number, month: number) {
  return client
    .get<FoodWasteResponse[]>(`/budget-books/${bookId}/food-waste`, { params: { year, month } })
    .then((r) => r.data);
}

export function getFoodWasteStats(bookId: number, year: number, month: number) {
  return client
    .get<FoodWasteStatsResponse>(`/budget-books/${bookId}/food-waste/stats`, { params: { year, month } })
    .then((r) => r.data);
}

export function createFoodWaste(bookId: number, req: FoodWasteCreateRequest) {
  return client
    .post<FoodWasteResponse>(`/budget-books/${bookId}/food-waste`, req)
    .then((r) => r.data);
}

export function updateFoodWaste(bookId: number, recordId: number, req: FoodWasteUpdateRequest) {
  return client
    .patch<FoodWasteResponse>(`/budget-books/${bookId}/food-waste/${recordId}`, req)
    .then((r) => r.data);
}

export function deleteFoodWaste(bookId: number, recordId: number) {
  return client.delete(`/budget-books/${bookId}/food-waste/${recordId}`);
}

export function getFoodWasteYearlyStats(bookId: number, year: number) {
  return client
    .get<FoodWasteMonthlyStatsResponse[]>(`/budget-books/${bookId}/food-waste/yearly-stats`, { params: { year } })
    .then((r) => r.data);
}
