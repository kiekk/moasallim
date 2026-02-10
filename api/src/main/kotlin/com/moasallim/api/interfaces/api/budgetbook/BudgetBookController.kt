package com.moasallim.api.interfaces.api.budgetbook

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.budgetbook.request.BudgetBookUpdateRequest
import com.moasallim.api.application.budgetbook.request.JoinByInviteCodeRequest
import com.moasallim.api.application.budgetbook.response.BudgetBookMemberResponse
import com.moasallim.api.application.budgetbook.response.BudgetBookResponse
import com.moasallim.api.application.budgetbook.response.InviteCodeResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books")
class BudgetBookController(
    private val budgetBookFacade: BudgetBookFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @RequestBody request: BudgetBookCreateRequest,
    ): ResponseEntity<BudgetBookResponse> {
        val response = budgetBookFacade.create(user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getMyBudgetBooks(
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<List<BudgetBookResponse>> {
        val response = budgetBookFacade.getMyBudgetBooks(user.id)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{bookId}")
    fun getById(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<BudgetBookResponse> {
        val response = budgetBookFacade.getById(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{bookId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: BudgetBookUpdateRequest,
    ): ResponseEntity<BudgetBookResponse> {
        val response = budgetBookFacade.update(bookId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{bookId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<Void> {
        budgetBookFacade.delete(bookId, user.id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{bookId}/invite")
    fun generateInviteCode(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<InviteCodeResponse> {
        val response = budgetBookFacade.generateInviteCode(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/join")
    fun joinByInviteCode(
        @CurrentUser user: UserPrincipal,
        @RequestBody request: JoinByInviteCodeRequest,
    ): ResponseEntity<BudgetBookResponse> {
        val response = budgetBookFacade.joinByInviteCode(user.id, request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{bookId}/members")
    fun getMembers(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<List<BudgetBookMemberResponse>> {
        val response = budgetBookFacade.getMembers(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{bookId}/members/{memberId}")
    fun removeMember(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable memberId: Long,
    ): ResponseEntity<Void> {
        budgetBookFacade.removeMember(bookId, memberId, user.id)
        return ResponseEntity.noContent().build()
    }

    @DeleteMapping("/{bookId}/members/me")
    fun leave(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<Void> {
        budgetBookFacade.leave(bookId, user.id)
        return ResponseEntity.noContent().build()
    }
}
