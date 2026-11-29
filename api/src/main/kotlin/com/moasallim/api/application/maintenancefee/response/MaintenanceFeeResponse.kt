package com.moasallim.api.application.maintenancefee.response

import com.moasallim.api.domain.maintenancefee.MaintenanceFee
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachment
import java.time.LocalDate
import java.time.LocalDateTime

data class MaintenanceFeeResponse(
    val id: Long,
    val budgetBookId: Long,
    val year: Int,
    val month: Int,
    val amount: Long,
    val paidDate: LocalDate?,
    val notes: String?,
    val attachments: List<AttachmentResponse>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
) {
    companion object {
        fun from(fee: MaintenanceFee, attachments: List<MaintenanceFeeAttachment>): MaintenanceFeeResponse {
            return MaintenanceFeeResponse(
                id = fee.id!!,
                budgetBookId = fee.budgetBookId,
                year = fee.year,
                month = fee.month,
                amount = fee.amount,
                paidDate = fee.paidDate,
                notes = fee.notes,
                attachments = attachments.map { AttachmentResponse.from(it) },
                createdAt = fee.createdAt,
                updatedAt = fee.updatedAt,
            )
        }
    }
}
