import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  getBudgetBooks,
  createBudgetBook,
  generateInviteCode,
  joinByInviteCode,
  getMembers,
  removeMember,
  leaveBook,
} from '@/api/budgetBooks';
import type { BudgetBookCreateRequest, JoinByInviteCodeRequest } from '@/types/budgetBook';

export function useBudgetBooks() {
  return useQuery({
    queryKey: ['budgetBooks'],
    queryFn: getBudgetBooks,
  });
}

export function useCreateBudgetBook() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: BudgetBookCreateRequest) => createBudgetBook(req),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['budgetBooks'] }),
  });
}

export function useGenerateInviteCode(bookId: number | null) {
  return useMutation({
    mutationFn: () => generateInviteCode(bookId!),
  });
}

export function useMembers(bookId: number | null) {
  return useQuery({
    queryKey: ['members', bookId],
    queryFn: () => getMembers(bookId!),
    enabled: !!bookId,
  });
}

export function useJoinByInviteCode() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: JoinByInviteCodeRequest) => joinByInviteCode(req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgetBooks'] });
    },
  });
}

export function useRemoveMember(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (memberId: number) => removeMember(bookId!, memberId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['members', bookId] });
    },
  });
}

export function useLeaveBook() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (bookId: number) => leaveBook(bookId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgetBooks'] });
    },
  });
}
