export interface AnnualSummaryResponse {
  year: number;
  months: { month: number; income: number; expense: number; savings: number }[];
  totalIncome: number;
  totalExpense: number;
  totalSavings: number;
  savingsRate: number;
}

export interface MonthlyReportResponse {
  year: number;
  month: number;
  summary: string;
  totalIncome: number;
  totalExpense: number;
  savings: number;
  savingsRate: number;
  topCategories: { name: string; amount: number; percent: number }[];
  aiAnalysis: string | null;
}
