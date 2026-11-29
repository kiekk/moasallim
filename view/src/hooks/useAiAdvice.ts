import { useMutation } from '@tanstack/react-query';
import { getFinancialAdvice } from '@/api/ai';
import type { AiAdviceRequest } from '@/types/ai';

export function useAiAdvice(bookId: number | null) {
  return useMutation({
    mutationFn: (request: AiAdviceRequest) => getFinancialAdvice(bookId!, request),
  });
}
