export type TransactionType = 'INCOME' | 'EXPENSE';
export type PaymentType = 'CARD' | 'CASH' | 'ACCOUNT';

export interface TransactionResponse {
  id: number;
  budgetBookId: number;
  categoryId: number;
  categoryName: string | null;
  memberId: number;
  memberNickname: string | null;
  type: string;
  amount: number;
  description: string | null;
  transactionDate: string;
  paymentType: string | null;
  paymentDetail: string | null;
  accountNumber: string | null;
}

export interface TransactionPageResponse {
  content: TransactionResponse[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface TransactionCreateRequest {
  categoryId: number;
  memberId: number;
  type: TransactionType;
  amount: number;
  description?: string;
  transactionDate: string;
  paymentType?: PaymentType;
  paymentDetail?: string;
  accountNumber?: string;
}

export interface TransactionUpdateRequest {
  categoryId: number;
  memberId: number;
  type: TransactionType;
  amount: number;
  description?: string;
  transactionDate: string;
  paymentType?: PaymentType;
  paymentDetail?: string;
  accountNumber?: string;
}

export interface TransactionListParams {
  year?: number;
  month?: number;
  type?: TransactionType;
  categoryId?: number;
  memberId?: number;
  page?: number;
  size?: number;
}
