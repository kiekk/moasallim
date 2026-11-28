package com.moasallim.api.infrastructure.ai

import com.moasallim.api.domain.ai.AiAdvisorService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class GeminiAiAdvisorService(
    private val webClientBuilder: WebClient.Builder,
    @Value("\${gemini.default-api-key:}") private val defaultApiKey: String,
) : AiAdvisorService {

    private val geminiBaseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"

    override fun getFinancialAdvice(dashboardData: String, apiKey: String?): String {
        val resolvedKey = apiKey?.takeIf { it.isNotBlank() } ?: defaultApiKey.takeIf { it.isNotBlank() }
        if (resolvedKey == null) {
            return "Gemini API 키가 필요합니다. Google AI Studio(aistudio.google.com)에서 무료로 발급받아 설정 페이지에서 등록해 주세요."
        }
        val url = "$geminiBaseUrl?key=$resolvedKey"

        val requestBody = mapOf(
            "contents" to listOf(
                mapOf("parts" to listOf(mapOf("text" to dashboardData)))
            ),
            "systemInstruction" to mapOf(
                "parts" to listOf(
                    mapOf("text" to "당신은 전문 자산관리사입니다. 가계부 데이터를 분석하여 맞춤형 금융 조언을 제공합니다. 한국어로 답변하세요.")
                )
            ),
            "generationConfig" to mapOf("temperature" to 0.7)
        )

        return runCatching {
            val response = webClientBuilder.build()
                .post()
                .uri(url)
                .header("Content-Type", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map::class.java)
                .block()

            @Suppress("UNCHECKED_CAST")
            val candidates = response?.get("candidates") as? List<Map<String, Any>>
            val content = candidates?.firstOrNull()?.get("content") as? Map<String, Any>
            val parts = content?.get("parts") as? List<Map<String, Any>>
            parts?.firstOrNull()?.get("text") as? String
                ?: "지출 내역을 분석 중입니다. 더 많은 내역을 입력하시면 구체적인 조언이 가능합니다."
        }.getOrElse {
            "AI 조언을 가져올 수 없습니다. API 키가 유효한지 확인해 주세요."
        }
    }
}
