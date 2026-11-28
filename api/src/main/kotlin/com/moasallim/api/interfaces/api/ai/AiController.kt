package com.moasallim.api.interfaces.api.ai

import com.moasallim.api.application.ai.AiFacade
import com.moasallim.api.application.ai.request.AiAdviceRequest
import com.moasallim.api.application.ai.response.AiAdviceResponse
import com.moasallim.api.domain.ai.ReceiptOcrResult
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/ai")
class AiController(
    private val aiFacade: AiFacade,
) {

    @PostMapping("/advice")
    fun getAdvice(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: AiAdviceRequest,
    ): ResponseEntity<AiAdviceResponse> {
        val response = aiFacade.getAdvice(bookId, user.id, request.dashboardSummary)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/receipt-ocr", consumes = ["multipart/form-data"])
    fun extractReceipt(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<ReceiptOcrResult> {
        val response = aiFacade.extractReceipt(user.id, file.bytes, file.contentType ?: "image/jpeg")
        return ResponseEntity.ok(response)
    }
}
