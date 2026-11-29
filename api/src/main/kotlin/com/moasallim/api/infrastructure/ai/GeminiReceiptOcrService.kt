package com.moasallim.api.infrastructure.ai

import com.moasallim.api.domain.ai.ReceiptOcrResult
import com.moasallim.api.domain.ai.ReceiptOcrService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import java.util.Base64

@Service
class GeminiReceiptOcrService(
    private val webClientBuilder: WebClient.Builder,
    @Value("\${gemini.default-api-key:}") private val defaultApiKey: String,
) : ReceiptOcrService {

    private val geminiBaseUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"

    override fun extractFromReceipt(imageData: ByteArray, contentType: String, apiKey: String?): ReceiptOcrResult {
        val resolvedKey = apiKey?.takeIf { it.isNotBlank() } ?: defaultApiKey.takeIf { it.isNotBlank() }
            ?: return ReceiptOcrResult(null, null, null, emptyList())

        val base64Data = Base64.getEncoder().encodeToString(imageData)
        val url = "$geminiBaseUrl?key=$resolvedKey"

        val requestBody = mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf(
                            "inlineData" to mapOf(
                                "mimeType" to contentType,
                                "data" to base64Data,
                            )
                        ),
                        mapOf(
                            "text" to "이 영수증에서 총 결제금액, 날짜, 상호명을 추출해 주세요. " +
                                "JSON 형식으로 {\"amount\": 숫자, \"date\": \"YYYY-MM-DD\", \"description\": \"상호명\", \"items\": [\"품목1\",\"품목2\"]} " +
                                "형태로만 응답해 주세요. 다른 텍스트 없이 JSON만 출력하세요."
                        ),
                    )
                )
            ),
            "generationConfig" to mapOf("temperature" to 0.1),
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
            val text = parts?.firstOrNull()?.get("text") as? String ?: return ReceiptOcrResult(null, null, null, emptyList())

            parseOcrResult(text)
        }.getOrElse {
            ReceiptOcrResult(null, null, null, emptyList())
        }
    }

    private fun parseOcrResult(text: String): ReceiptOcrResult {
        val jsonText = extractJson(text) ?: return ReceiptOcrResult(null, null, null, emptyList())

        val amount = extractLongField(jsonText, "amount")
        val date = extractStringField(jsonText, "date")
        val description = extractStringField(jsonText, "description")
        val items = extractStringList(jsonText, "items")

        return ReceiptOcrResult(
            amount = amount,
            date = date,
            description = description,
            items = items,
        )
    }

    private fun extractJson(text: String): String? {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start == -1 || end == -1 || start >= end) return null
        return text.substring(start, end + 1)
    }

    private fun extractLongField(json: String, field: String): Long? {
        val regex = Regex("\"$field\"\\s*:\\s*(\\d+)")
        return regex.find(json)?.groupValues?.get(1)?.toLongOrNull()
    }

    private fun extractStringField(json: String, field: String): String? {
        val regex = Regex("\"$field\"\\s*:\\s*\"([^\"]+)\"")
        return regex.find(json)?.groupValues?.get(1)
    }

    private fun extractStringList(json: String, field: String): List<String> {
        val arrayRegex = Regex("\"$field\"\\s*:\\s*\\[([^\\]]*)]")
        val arrayContent = arrayRegex.find(json)?.groupValues?.get(1) ?: return emptyList()
        val itemRegex = Regex("\"([^\"]+)\"")
        return itemRegex.findAll(arrayContent).map { it.groupValues[1] }.toList()
    }
}
