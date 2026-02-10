import client from './client';
import type {
  BudgetBookResponse,
  BudgetBookCreateRequest,
  BudgetBookUpdateRequest,
  BudgetBookMemberResponse,
  JoinByInviteCodeRequest,
  InviteCodeResponse,
} from '@/types/budgetBook';

export function getBudgetBooks() {
  return client.get<{ data: BudgetBookResponse[] }>('/budget-books').then((r) => r.data.data);
}

export function getBudgetBook(bookId: number) {
  return client.get<{ data: BudgetBookResponse }>(`/budget-books/${bookId}`).then((r) => r.data.data);
}

export function createBudgetBook(req: BudgetBookCreateRequest) {
  return client.post<{ data: BudgetBookResponse }>('/budget-books', req).then((r) => r.data.data);
}

export function updateBudgetBook(bookId: number, req: BudgetBookUpdateRequest) {
  return client.patch<{ data: BudgetBookResponse }>(`/budget-books/${bookId}`, req).then((r) => r.data.data);
}

export function deleteBudgetBook(bookId: number) {
  return client.delete(`/budget-books/${bookId}`);
}

export function generateInviteCode(bookId: number) {
  return client.post<{ data: InviteCodeResponse }>(`/budget-books/${bookId}/invite`).then((r) => r.data.data);
}

export function joinByInviteCode(req: JoinByInviteCodeRequest) {
  return client.post<{ data: BudgetBookResponse }>('/budget-books/join', req).then((r) => r.data.data);
}

export function getMembers(bookId: number) {
  return client.get<{ data: BudgetBookMemberResponse[] }>(`/budget-books/${bookId}/members`).then((r) => r.data.data);
}

export function removeMember(bookId: number, memberId: number) {
  return client.delete(`/budget-books/${bookId}/members/${memberId}`);
}

export function leaveBook(bookId: number) {
  return client.delete(`/budget-books/${bookId}/members/me`);
}
