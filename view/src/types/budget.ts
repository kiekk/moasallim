export interface MonthlyBudgetResponse {
  id: number;
  year: number;
  month: number;
  amount: number;
}

export interface MonthlyBudgetRequest {
  amount: number;
}
