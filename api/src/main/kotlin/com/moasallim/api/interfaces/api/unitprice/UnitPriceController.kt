package com.moasallim.api.interfaces.api.unitprice

import com.moasallim.api.application.unitprice.UnitPriceFacade
import com.moasallim.api.application.unitprice.request.UnitPriceUpsertRequest
import com.moasallim.api.application.unitprice.response.CostCalculationResponse
import com.moasallim.api.application.unitprice.response.UnitPriceResponse
import com.moasallim.api.domain.unitprice.UnitPriceType
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/unit-prices")
class UnitPriceController(
    private val unitPriceFacade: UnitPriceFacade,
) {

    @GetMapping
    fun getUnitPrices(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
    ): ResponseEntity<List<UnitPriceResponse>> {
        val response = unitPriceFacade.getUnitPrices(bookId, user.id)
        return ResponseEntity.ok(response)
    }

    @PutMapping
    fun upsert(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: UnitPriceUpsertRequest,
    ): ResponseEntity<UnitPriceResponse> {
        val response = unitPriceFacade.upsert(bookId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{priceId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable priceId: Long,
    ): ResponseEntity<Void> {
        unitPriceFacade.delete(bookId, priceId, user.id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/calculate")
    fun calculateCost(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam type: UnitPriceType,
        @RequestParam quantity: BigDecimal,
    ): ResponseEntity<CostCalculationResponse> {
        val response = unitPriceFacade.calculateCost(bookId, user.id, type, quantity)
        return ResponseEntity.ok(response)
    }
}
