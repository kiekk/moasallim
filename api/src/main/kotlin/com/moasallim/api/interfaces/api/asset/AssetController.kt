package com.moasallim.api.interfaces.api.asset

import com.moasallim.api.application.asset.AssetFacade
import com.moasallim.api.application.asset.request.AssetAccountCreateRequest
import com.moasallim.api.application.asset.request.AssetAccountUpdateRequest
import com.moasallim.api.application.asset.request.AssetBalanceRequest
import com.moasallim.api.application.asset.response.AssetAccountResponse
import com.moasallim.api.application.asset.response.AssetBalanceResponse
import com.moasallim.api.application.asset.response.AssetSummaryResponse
import com.moasallim.api.application.asset.response.AssetTrendResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/assets")
class AssetController(
    private val assetFacade: AssetFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: AssetAccountCreateRequest,
    ): ResponseEntity<AssetAccountResponse> {
        val response = assetFacade.createAccount(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getAccounts(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<List<AssetAccountResponse>> {
        return ResponseEntity.ok(assetFacade.getAccounts(bookId, user.id))
    }

    @PatchMapping("/{assetId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable assetId: Long,
        @RequestBody request: AssetAccountUpdateRequest,
    ): ResponseEntity<AssetAccountResponse> {
        return ResponseEntity.ok(assetFacade.updateAccount(bookId, assetId, user.id, request))
    }

    @DeleteMapping("/{assetId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable assetId: Long,
    ): ResponseEntity<Void> {
        assetFacade.deleteAccount(bookId, assetId, user.id)
        return ResponseEntity.noContent().build()
    }

    @PutMapping("/{assetId}/balances/{year}/{month}")
    fun setBalance(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable assetId: Long,
        @PathVariable year: Int,
        @PathVariable month: Int,
        @RequestBody request: AssetBalanceRequest,
    ): ResponseEntity<AssetBalanceResponse> {
        return ResponseEntity.ok(assetFacade.setBalance(bookId, assetId, year, month, user.id, request))
    }

    @GetMapping("/summary")
    fun getSummary(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<AssetSummaryResponse> {
        return ResponseEntity.ok(assetFacade.getSummary(bookId, year, month, user.id))
    }

    @GetMapping("/trend")
    fun getTrend(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam month: Int,
    ): ResponseEntity<List<AssetTrendResponse>> {
        return ResponseEntity.ok(assetFacade.getTrend(bookId, year, month, user.id))
    }
}
