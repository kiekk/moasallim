import client from './client';
import type { AiAdviceRequest, AiAdviceResponse } from '@/types/ai';

export function getFinancialAdvice(bookId: number, request: AiAdviceRequest) {
  return client
    .post<AiAdviceResponse>(`/budget-books/${bookId}/ai/advice`, request)
    .then((r) => r.data);
}
