export interface CategoryResponse {
  id: number;
  name: string;
  type: string;
  icon: string | null;
  color: string | null;
  sortOrder: number;
  isActive: boolean;
}

export interface CategoryCreateRequest {
  name: string;
  type: 'INCOME' | 'EXPENSE';
  icon?: string;
  color?: string;
  sortOrder?: number;
}

export interface CategoryUpdateRequest {
  name: string;
  icon?: string;
  color?: string;
  sortOrder?: number;
}
