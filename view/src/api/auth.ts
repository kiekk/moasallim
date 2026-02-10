import client from './client';
import type { MemberResponse, TokenResponse, TokenRefreshRequest } from '@/types/auth';

export function getMe() {
  return client.get<{ data: MemberResponse }>('/auth/me').then((r) => r.data.data);
}

export function refreshToken(req: TokenRefreshRequest) {
  return client.post<{ data: TokenResponse }>('/auth/refresh', req).then((r) => r.data.data);
}

export function logout() {
  return client.post('/auth/logout');
}
