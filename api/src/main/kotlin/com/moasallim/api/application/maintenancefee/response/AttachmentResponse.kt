package com.moasallim.api.application.maintenancefee.response

import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachment
import java.time.LocalDateTime

data class AttachmentResponse(
    val id: Long,
    val fileName: String,
    val fileUrl: String,
    val fileSize: Long,
    val contentType: String,
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(attachment: MaintenanceFeeAttachment): AttachmentResponse {
            return AttachmentResponse(
                id = attachment.id!!,
                fileName = attachment.fileName,
                fileUrl = attachment.fileUrl,
                fileSize = attachment.fileSize,
                contentType = attachment.contentType,
                createdAt = attachment.createdAt,
            )
        }
    }
}
