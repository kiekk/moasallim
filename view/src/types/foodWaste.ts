export interface FoodWasteResponse {
  id: number;
  budgetBookId: number;
  recordDate: string;
  weight: number;
  notes: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface FoodWasteStatsResponse {
  year: number;
  month: number;
  totalWeight: number;
  recordCount: number;
  dailyAverage: number;
}

export interface FoodWasteCreateRequest {
  recordDate: string;
  weight: number;
  notes?: string;
}

export interface FoodWasteUpdateRequest {
  recordDate: string;
  weight: number;
  notes?: string;
}

export interface FoodWasteMonthlyStatsResponse {
  month: number;
  totalWeight: number;
  recordCount: number;
}
