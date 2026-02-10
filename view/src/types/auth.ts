export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface TokenRefreshRequest {
  refreshToken: string;
}

export interface MemberResponse {
  id: number;
  email: string;
  nickname: string;
  profileImage: string | null;
  provider: string;
}
