package com.moasallim.api.domain.ai

interface ReceiptOcrService {
    fun extractFromReceipt(imageData: ByteArray, contentType: String, apiKey: String?): ReceiptOcrResult
}

data class ReceiptOcrResult(
    val amount: Long?,
    val date: String?,
    val description: String?,
    val items: List<String>,
)
