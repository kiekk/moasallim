export interface BudgetBookResponse {
  id: number;
  name: string;
  description: string | null;
  ownerId: number;
  inviteCode: string;
}

export interface BudgetBookCreateRequest {
  name: string;
  description?: string;
}

export interface BudgetBookUpdateRequest {
  name: string;
  description?: string;
}

export interface BudgetBookMemberResponse {
  id: number;
  memberId: number;
  memberNickname: string | null;
  role: string;
  nickname: string | null;
  joinedAt: string;
}

export interface JoinByInviteCodeRequest {
  inviteCode: string;
  nickname?: string;
}

export interface InviteCodeResponse {
  inviteCode: string;
}
