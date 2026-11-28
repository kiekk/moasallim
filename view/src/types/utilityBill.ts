export type UtilityBillType = 'ELECTRICITY' | 'GAS' | 'WATER';

export interface UtilityBillResponse {
  id: number;
  budgetBookId: number;
  year: number;
  month: number;
  type: string;
  amount: number;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface UtilityBillCreateRequest {
  year: number;
  month: number;
  type: UtilityBillType;
  amount: number;
  notes?: string;
}

export interface UtilityBillUpdateRequest {
  amount: number;
  notes?: string;
}
