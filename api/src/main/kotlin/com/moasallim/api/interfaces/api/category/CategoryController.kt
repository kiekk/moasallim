package com.moasallim.api.interfaces.api.category

import com.moasallim.api.application.category.CategoryFacade
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.category.request.CategoryUpdateRequest
import com.moasallim.api.application.category.response.CategoryResponse
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/categories")
class CategoryController(
    private val categoryFacade: CategoryFacade,
) {

    @PostMapping
    fun create(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestBody request: CategoryCreateRequest,
    ): ResponseEntity<CategoryResponse> {
        val response = categoryFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getCategories(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam(required = false) type: CategoryType?,
    ): ResponseEntity<List<CategoryResponse>> {
        val response = categoryFacade.getCategories(bookId, user.id, type)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{id}")
    fun update(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable id: Long,
        @RequestBody request: CategoryUpdateRequest,
    ): ResponseEntity<CategoryResponse> {
        val response = categoryFacade.update(bookId, id, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{id}")
    fun deactivate(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @PathVariable id: Long,
    ): ResponseEntity<CategoryResponse> {
        val response = categoryFacade.deactivate(bookId, id, user.id)
        return ResponseEntity.ok(response)
    }
}
