package com.moasallim.api.interfaces.api.utilitybill

import com.moasallim.api.application.utilitybill.UtilityBillFacade
import com.moasallim.api.application.utilitybill.request.UtilityBillCreateRequest
import com.moasallim.api.application.utilitybill.request.UtilityBillUpdateRequest
import com.moasallim.api.application.utilitybill.response.UtilityBillResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/utility-bills")
class UtilityBillController(
    private val utilityBillFacade: UtilityBillFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: UtilityBillCreateRequest,
    ): ResponseEntity<UtilityBillResponse> {
        val response = utilityBillFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getList(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam(required = false) month: Int?,
    ): ResponseEntity<List<UtilityBillResponse>> {
        val response = if (month != null) {
            utilityBillFacade.getByYearAndMonth(bookId, user.id, year, month)
        } else {
            utilityBillFacade.getByYear(bookId, user.id, year)
        }
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{billId}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable billId: Long,
        @RequestBody request: UtilityBillUpdateRequest,
    ): ResponseEntity<UtilityBillResponse> {
        val response = utilityBillFacade.update(bookId, billId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{billId}")
    fun delete(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable billId: Long,
    ): ResponseEntity<Void> {
        utilityBillFacade.delete(bookId, billId, user.id)
        return ResponseEntity.noContent().build()
    }
}
