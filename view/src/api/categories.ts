import client from './client';
import type { CategoryResponse, CategoryCreateRequest, CategoryUpdateRequest } from '@/types/category';

export function getCategories(bookId: number, type?: 'INCOME' | 'EXPENSE') {
  return client
    .get<CategoryResponse[]>(`/budget-books/${bookId}/categories`, {
      params: type ? { type } : undefined,
    })
    .then((r) => r.data);
}

export function createCategory(bookId: number, req: CategoryCreateRequest) {
  return client.post<CategoryResponse>(`/budget-books/${bookId}/categories`, req).then((r) => r.data);
}

export function updateCategory(bookId: number, id: number, req: CategoryUpdateRequest) {
  return client.patch<CategoryResponse>(`/budget-books/${bookId}/categories/${id}`, req).then((r) => r.data);
}

export function deleteCategory(bookId: number, id: number) {
  return client.delete(`/budget-books/${bookId}/categories/${id}`);
}
