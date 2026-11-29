package com.moasallim.api.interfaces.api.foodwaste

import com.moasallim.api.application.foodwaste.FoodWasteFacade
import com.moasallim.api.application.foodwaste.request.FoodWasteCreateRequest
import com.moasallim.api.application.foodwaste.request.FoodWasteUpdateRequest
import com.moasallim.api.application.foodwaste.response.FoodWasteMonthlyStatsResponse
import com.moasallim.api.application.foodwaste.response.FoodWasteResponse
import com.moasallim.api.application.foodwaste.response.FoodWasteStatsResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/food-waste")
class FoodWasteController(
    private val foodWasteFacade: FoodWasteFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: FoodWasteCreateRequest,
    ): ResponseEntity<FoodWasteResponse> {
        val response = foodWasteFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getByMonth(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<List<FoodWasteResponse>> {
        val response = foodWasteFacade.getByMonth(bookId, user.id, year, month)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/stats")
    fun getStats(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<FoodWasteStatsResponse> {
        val response = foodWasteFacade.getStats(bookId, user.id, year, month)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/yearly-stats")
    fun getYearlyStats(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
    ): ResponseEntity<List<FoodWasteMonthlyStatsResponse>> {
        val response = foodWasteFacade.getYearlyStats(bookId, user.id, year)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{recordId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable recordId: Long,
        @RequestBody request: FoodWasteUpdateRequest,
    ): ResponseEntity<FoodWasteResponse> {
        val response = foodWasteFacade.update(bookId, recordId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{recordId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable recordId: Long,
    ): ResponseEntity<Void> {
        foodWasteFacade.delete(bookId, recordId, user.id)
        return ResponseEntity.noContent().build()
    }
}
