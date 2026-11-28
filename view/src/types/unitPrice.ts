export interface UnitPriceResponse {
  id: number;
  type: string;
  typeLabel: string;
  pricePerUnit: number;
  unit: string;
  notes: string | null;
}

export interface UnitPriceUpsertRequest {
  type: string;
  pricePerUnit: number;
  unit: string;
  notes?: string;
}
