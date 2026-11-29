export type AssetType = 'DEPOSIT' | 'SAVINGS' | 'INVESTMENT' | 'REAL_ESTATE' | 'OTHER' | 'LOAN';

export const ASSET_TYPE_LABELS: Record<AssetType, string> = {
  DEPOSIT: '입출금',
  SAVINGS: '예·적금',
  INVESTMENT: '투자',
  REAL_ESTATE: '부동산·보증금',
  OTHER: '기타',
  LOAN: '대출',
};

export interface AssetAccountResponse {
  id: number;
  name: string;
  type: AssetType;
  ownerMemberId: number | null;
  ownerNickname: string | null;
  sortOrder: number;
}

export interface AssetAccountRequest {
  name: string;
  type: AssetType;
  ownerMemberId?: number | null;
  sortOrder?: number;
}

export interface AssetBalanceResponse {
  assetId: number;
  year: number;
  month: number;
  amount: number;
}

export interface AssetSummaryAccount {
  id: number;
  name: string;
  type: AssetType;
  ownerMemberId: number | null;
  ownerNickname: string | null;
  balance: number;
  balanceYear: number | null;
  balanceMonth: number | null;
}

export interface AssetSummaryResponse {
  year: number;
  month: number;
  netWorth: number;
  totalAssets: number;
  totalLiabilities: number;
  previousNetWorth: number | null;
  change: number | null;
  accounts: AssetSummaryAccount[];
}

export interface AssetTrendResponse {
  year: number;
  month: number;
  netWorth: number;
  totalAssets: number;
  totalLiabilities: number;
}
