package com.moasallim.api.interfaces.api.spendingoal

import com.moasallim.api.application.spendingoal.SpendingGoalFacade
import com.moasallim.api.application.spendingoal.request.SpendingGoalCreateRequest
import com.moasallim.api.application.spendingoal.request.SpendingGoalUpdateRequest
import com.moasallim.api.application.spendingoal.response.SpendingGoalResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/spending-goals")
class SpendingGoalController(
    private val spendingGoalFacade: SpendingGoalFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: SpendingGoalCreateRequest,
    ): ResponseEntity<SpendingGoalResponse> {
        val response = spendingGoalFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getGoals(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<List<SpendingGoalResponse>> {
        val response = spendingGoalFacade.getGoals(bookId, user.id, year, month)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{goalId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable goalId: Long,
        @RequestBody request: SpendingGoalUpdateRequest,
    ): ResponseEntity<SpendingGoalResponse> {
        val response = spendingGoalFacade.update(bookId, goalId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{goalId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable goalId: Long,
    ): ResponseEntity<Void> {
        spendingGoalFacade.delete(bookId, goalId, user.id)
        return ResponseEntity.noContent().build()
    }
}
