import client from './client';
import type { MemberSettingsResponse, UpdateGeminiApiKeyRequest } from '@/types/memberSettings';

export function getSettings() {
  return client.get<MemberSettingsResponse>('/settings').then((r) => r.data);
}

export function updateGeminiApiKey(request: UpdateGeminiApiKeyRequest) {
  return client.put<MemberSettingsResponse>('/settings/gemini-api-key', request).then((r) => r.data);
}

export function deleteGeminiApiKey() {
  return client.delete('/settings/gemini-api-key');
}
