import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api/categories';
import type { CategoryCreateRequest, CategoryUpdateRequest } from '@/types/category';

export function useCategories(bookId: number | null, type?: 'INCOME' | 'EXPENSE') {
  return useQuery({
    queryKey: ['categories', bookId, type],
    queryFn: () => getCategories(bookId!, type),
    enabled: !!bookId,
  });
}

export function useCreateCategory(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (req: CategoryCreateRequest) => createCategory(bookId!, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['categories', bookId] });
    },
  });
}

export function useUpdateCategory(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, req }: { id: number; req: CategoryUpdateRequest }) =>
      updateCategory(bookId!, id, req),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['categories', bookId] });
    },
  });
}

export function useDeleteCategory(bookId: number | null) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => deleteCategory(bookId!, id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['categories', bookId] });
    },
  });
}
