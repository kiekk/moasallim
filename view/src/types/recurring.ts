export interface RecurringTransactionResponse {
  id: number;
  budgetBookId: number;
  categoryId: number;
  categoryName: string | null;
  memberId: number;
  memberNickname: string | null;
  type: string;
  amount: number;
  description: string | null;
  paymentType: string | null;
  paymentDetail: string | null;
  dayOfMonth: number;
  isActive: boolean;
}

export interface RecurringTransactionCreateRequest {
  categoryId: number;
  memberId: number;
  type: 'INCOME' | 'EXPENSE';
  amount: number;
  description?: string;
  paymentType?: string;
  paymentDetail?: string;
  accountNumber?: string;
  dayOfMonth: number;
}

export interface RecurringTransactionUpdateRequest extends RecurringTransactionCreateRequest {}
