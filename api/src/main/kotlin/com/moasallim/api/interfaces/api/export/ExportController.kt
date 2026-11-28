package com.moasallim.api.interfaces.api.export

import com.moasallim.api.application.export.ExportFacade
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/budget-books/{bookId}/export")
class ExportController(
    private val exportFacade: ExportFacade,
) {

    @GetMapping("/transactions")
    fun exportTransactions(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
        @RequestParam(required = false) month: Int?,
    ): ResponseEntity<ByteArray> {
        val csv = exportFacade.exportTransactionsCsv(bookId, user.id, year, month)
        val filename = if (month != null) {
            "transactions_${year}_${month.toString().padStart(2, '0')}.csv"
        } else {
            "transactions_${year}.csv"
        }
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv; charset=UTF-8")
            .header("Content-Disposition", "attachment; filename=\"$filename\"")
            .body(csv.toByteArray(Charsets.UTF_8))
    }

    @GetMapping("/maintenance-fees")
    fun exportMaintenanceFees(
        @CurrentUser user: UserPrincipal,
        @PathVariable bookId: Long,
        @RequestParam year: Int,
    ): ResponseEntity<ByteArray> {
        val csv = exportFacade.exportMaintenanceFeesCsv(bookId, user.id, year)
        val filename = "maintenance_fees_${year}.csv"
        return ResponseEntity.ok()
            .header("Content-Type", "text/csv; charset=UTF-8")
            .header("Content-Disposition", "attachment; filename=\"$filename\"")
            .body(csv.toByteArray(Charsets.UTF_8))
    }
}
