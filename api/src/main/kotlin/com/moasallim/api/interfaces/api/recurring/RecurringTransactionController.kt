package com.moasallim.api.interfaces.api.recurring

import com.moasallim.api.application.recurring.RecurringTransactionFacade
import com.moasallim.api.application.recurring.request.RecurringTransactionCreateRequest
import com.moasallim.api.application.recurring.request.RecurringTransactionUpdateRequest
import com.moasallim.api.application.recurring.response.RecurringTransactionResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/recurring-transactions")
class RecurringTransactionController(
    private val recurringTransactionFacade: RecurringTransactionFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: RecurringTransactionCreateRequest,
    ): ResponseEntity<RecurringTransactionResponse> {
        val response = recurringTransactionFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getAll(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<List<RecurringTransactionResponse>> {
        val response = recurringTransactionFacade.getAll(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{id}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable id: Long,
        @RequestBody request: RecurringTransactionUpdateRequest,
    ): ResponseEntity<RecurringTransactionResponse> {
        val response = recurringTransactionFacade.update(bookId, id, user.id, request)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{id}/toggle")
    fun toggleActive(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable id: Long,
    ): ResponseEntity<RecurringTransactionResponse> {
        val response = recurringTransactionFacade.toggleActive(bookId, id, user.id)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable id: Long,
    ): ResponseEntity<Void> {
        recurringTransactionFacade.delete(bookId, id, user.id)
        return ResponseEntity.noContent().build()
    }
}
