export interface DashboardResponse {
  budget: {
    amount: number;
    usedAmount: number;
    usagePercent: number;
  };
  summary: {
    totalIncome: number;
    totalExpense: number;
    balance: number;
  };
  comparison: {
    previousBalance: number;
    currentBalance: number;
    changePercent: number;
    direction: string;
  };
}

export interface TopExpenseResponse {
  id: number;
  categoryName: string | null;
  memberNickname: string | null;
  amount: number;
  description: string | null;
  transactionDate: string;
}

export interface MonthlyTrendResponse {
  items: {
    year: number;
    month: number;
    totalIncome: number;
    totalExpense: number;
  }[];
}

export interface AnnualTrendResponse {
  items: {
    year: number;
    totalIncome: number;
    totalExpense: number;
  }[];
}

export interface DailyTrendResponse {
  items: {
    day: number;
    totalIncome: number;
    totalExpense: number;
  }[];
}

export interface CategoryBreakdownResponse {
  items: {
    categoryId: number;
    categoryName: string;
    type: string;
    totalAmount: number;
    percentage: number;
  }[];
}
