package com.moasallim.api.interfaces.api.maintenancefee

import com.moasallim.api.application.maintenancefee.MaintenanceFeeFacade
import com.moasallim.api.application.maintenancefee.request.MaintenanceFeeCreateRequest
import com.moasallim.api.application.maintenancefee.request.MaintenanceFeeUpdateRequest
import com.moasallim.api.application.maintenancefee.response.AttachmentResponse
import com.moasallim.api.application.maintenancefee.response.MaintenanceFeeResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/maintenance-fees")
class MaintenanceFeeController(
    private val maintenanceFeeFacade: MaintenanceFeeFacade,
) {

    @PostMapping
    fun create(
        @PathVariable bookId: Long,
        @CurrentUser user: UserPrincipal,
        @RequestBody request: MaintenanceFeeCreateRequest,
    ): ResponseEntity<MaintenanceFeeResponse> {
        val response = maintenanceFeeFacade.create(bookId, user.id, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @GetMapping
    fun getByYear(
        @PathVariable bookId: Long,
        @CurrentUser user: UserPrincipal,
        @RequestParam year: Int,
    ): ResponseEntity<List<MaintenanceFeeResponse>> {
        val response = maintenanceFeeFacade.getByYear(bookId, user.id, year)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/{feeId}")
    fun getById(
        @PathVariable bookId: Long,
        @PathVariable feeId: Long,
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<MaintenanceFeeResponse> {
        val response = maintenanceFeeFacade.getById(bookId, feeId, user.id)
        return ResponseEntity.ok(response)
    }

    @PatchMapping("/{feeId}")
    fun update(
        @PathVariable bookId: Long,
        @PathVariable feeId: Long,
        @CurrentUser user: UserPrincipal,
        @RequestBody request: MaintenanceFeeUpdateRequest,
    ): ResponseEntity<MaintenanceFeeResponse> {
        val response = maintenanceFeeFacade.update(bookId, feeId, user.id, request)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{feeId}")
    fun delete(
        @PathVariable bookId: Long,
        @PathVariable feeId: Long,
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<Void> {
        maintenanceFeeFacade.delete(bookId, feeId, user.id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{feeId}/attachments")
    fun uploadAttachment(
        @PathVariable bookId: Long,
        @PathVariable feeId: Long,
        @CurrentUser user: UserPrincipal,
        @RequestParam("file") file: MultipartFile,
    ): ResponseEntity<AttachmentResponse> {
        val response = maintenanceFeeFacade.uploadAttachment(
            bookId = bookId,
            feeId = feeId,
            memberId = user.id,
            fileName = file.originalFilename ?: file.name,
            data = file.bytes,
            contentType = file.contentType ?: "application/octet-stream",
            fileSize = file.size,
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @DeleteMapping("/{feeId}/attachments/{attachmentId}")
    fun deleteAttachment(
        @PathVariable bookId: Long,
        @PathVariable feeId: Long,
        @PathVariable attachmentId: Long,
        @CurrentUser user: UserPrincipal,
    ): ResponseEntity<Void> {
        maintenanceFeeFacade.deleteAttachment(bookId, feeId, attachmentId, user.id)
        return ResponseEntity.noContent().build()
    }
}
