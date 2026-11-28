package com.moasallim.api.application.ai

import com.moasallim.api.application.ai.response.AiAdviceResponse
import com.moasallim.api.domain.ai.AiAdvisorService
import com.moasallim.api.domain.ai.ReceiptOcrResult
import com.moasallim.api.domain.ai.ReceiptOcrService
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.membersettings.MemberSettingsService
import org.jasypt.encryption.StringEncryptor
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Component

@Component
class AiFacade(
    private val budgetBookService: BudgetBookService,
    private val memberSettingsService: MemberSettingsService,
    private val aiAdvisorService: AiAdvisorService,
    private val receiptOcrService: ReceiptOcrService,
    @Qualifier("jasyptStringEncryptor") private val stringEncryptor: StringEncryptor,
) {

    fun getAdvice(bookId: Long, memberId: Long, dashboardSummary: String): AiAdviceResponse {
        budgetBookService.validateMembership(bookId, memberId)

        val settings = memberSettingsService.getByMemberId(memberId)
        val encryptedKey = settings?.geminiApiKey
        val decryptedKey = encryptedKey?.let {
            runCatching { stringEncryptor.decrypt(it) }.getOrNull()
        }

        val advice = aiAdvisorService.getFinancialAdvice(dashboardSummary, decryptedKey)
        return AiAdviceResponse(advice = advice, hasApiKey = decryptedKey != null)
    }

    fun extractReceipt(memberId: Long, imageData: ByteArray, contentType: String): ReceiptOcrResult {
        val settings = memberSettingsService.getByMemberId(memberId)
        val encryptedKey = settings?.geminiApiKey
        val decryptedKey = encryptedKey?.let {
            runCatching { stringEncryptor.decrypt(it) }.getOrNull()
        }

        return receiptOcrService.extractFromReceipt(imageData, contentType, decryptedKey)
    }
}
