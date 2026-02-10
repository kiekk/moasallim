package com.moasallim.api.interfaces.api.transaction

import com.moasallim.api.application.transaction.TransactionFacade
import com.moasallim.api.application.transaction.request.TransactionCreateRequest
import com.moasallim.api.application.transaction.request.TransactionUpdateRequest
import com.moasallim.api.application.transaction.response.TransactionPageResponse
import com.moasallim.api.application.transaction.response.TransactionResponse
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/transactions")
class TransactionController(
    private val transactionFacade: TransactionFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: TransactionCreateRequest,
    ): ResponseEntity<TransactionResponse> {
        val response = transactionFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getTransactions(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam(required = false) year: Int?,
        @RequestParam(required = false) month: Int?,
        @RequestParam(required = false) type: TransactionType?,
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(required = false) memberId: Long?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<TransactionPageResponse> {
        val response = transactionFacade.getTransactions(
            bookId, user.id, year, month, type, categoryId, memberId, page, size
        )
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{txId}")
    fun getById(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable txId: Long,
    ): ResponseEntity<TransactionResponse> {
        val response = transactionFacade.getById(bookId, txId, user.id)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{txId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable txId: Long,
        @RequestBody request: TransactionUpdateRequest,
    ): ResponseEntity<TransactionResponse> {
        val response = transactionFacade.update(bookId, txId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{txId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable txId: Long,
    ): ResponseEntity<Void> {
        transactionFacade.delete(bookId, txId, user.id)
        return ResponseEntity.noContent().build()
    }
}
