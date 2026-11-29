export interface MemberSettingsResponse {
  hasGeminiApiKey: boolean;
  maskedGeminiApiKey: string | null;
}

export interface UpdateGeminiApiKeyRequest {
  geminiApiKey: string;
}
