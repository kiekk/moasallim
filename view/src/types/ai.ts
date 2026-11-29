export interface AiAdviceRequest {
  dashboardSummary: string;
}

export interface AiAdviceResponse {
  advice: string;
  hasApiKey: boolean;
}
