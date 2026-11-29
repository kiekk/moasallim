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
  return client.get<BudgetBookResponse[]>('/budget-books').then((r) => r.data);
}

export function getBudgetBook(bookId: number) {
  return client.get<BudgetBookResponse>(`/budget-books/${bookId}`).then((r) => r.data);
}

export function createBudgetBook(req: BudgetBookCreateRequest) {
  return client.post<BudgetBookResponse>('/budget-books', req).then((r) => r.data);
}

export function updateBudgetBook(bookId: number, req: BudgetBookUpdateRequest) {
  return client.patch<BudgetBookResponse>(`/budget-books/${bookId}`, req).then((r) => r.data);
}

export function deleteBudgetBook(bookId: number) {
  return client.delete(`/budget-books/${bookId}`);
}

export function generateInviteCode(bookId: number) {
  return client.post<InviteCodeResponse>(`/budget-books/${bookId}/invite`).then((r) => r.data);
}

export function joinByInviteCode(req: JoinByInviteCodeRequest) {
  return client.post<BudgetBookResponse>('/budget-books/join', req).then((r) => r.data);
}

export function getMembers(bookId: number) {
  return client.get<BudgetBookMemberResponse[]>(`/budget-books/${bookId}/members`).then((r) => r.data);
}

export function removeMember(bookId: number, memberId: number) {
  return client.delete(`/budget-books/${bookId}/members/${memberId}`);
}

export function leaveBook(bookId: number) {
  return client.delete(`/budget-books/${bookId}/members/me`);
}
