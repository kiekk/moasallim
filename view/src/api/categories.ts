import client from './client';
import type { CategoryResponse, CategoryCreateRequest, CategoryUpdateRequest } from '@/types/category';

export function getCategories(bookId: number, type?: 'INCOME' | 'EXPENSE') {
  return client
    .get<{ data: CategoryResponse[] }>(`/budget-books/${bookId}/categories`, {
      params: type ? { type } : undefined,
    })
    .then((r) => r.data.data);
}

export function createCategory(bookId: number, req: CategoryCreateRequest) {
  return client.post<{ data: CategoryResponse }>(`/budget-books/${bookId}/categories`, req).then((r) => r.data.data);
}

export function updateCategory(bookId: number, id: number, req: CategoryUpdateRequest) {
  return client.patch<{ data: CategoryResponse }>(`/budget-books/${bookId}/categories/${id}`, req).then((r) => r.data.data);
}

export function deleteCategory(bookId: number, id: number) {
  return client.delete<{ data: CategoryResponse }>(`/budget-books/${bookId}/categories/${id}`).then((r) => r.data.data);
}
