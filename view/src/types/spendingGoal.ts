export interface SpendingGoalResponse {
  id: number;
  name: string;
  targetAmount: number;
  currentAmount: number;
  achievementPercent: number;
  categoryId: number | null;
  categoryName: string | null;
  year: number;
  month: number;
}

export interface SpendingGoalCreateRequest {
  name: string;
  targetAmount: number;
  categoryId?: number;
  year: number;
  month: number;
}

export interface SpendingGoalUpdateRequest {
  name: string;
  targetAmount: number;
  categoryId?: number;
}
