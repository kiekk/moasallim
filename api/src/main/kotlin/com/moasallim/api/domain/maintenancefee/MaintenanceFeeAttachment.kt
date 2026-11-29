package com.moasallim.api.domain.maintenancefee

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "maintenance_fee_attachments")
class MaintenanceFeeAttachment(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val maintenanceFeeId: Long,

    @Column(nullable = false, length = 255)
    val fileName: String,

    @Column(nullable = false, length = 1000)
    val fileUrl: String,

    @Column(nullable = false)
    val fileSize: Long,

    @Column(nullable = false, length = 100)
    val contentType: String,

    @Column(nullable = false, length = 500)
    val storagePath: String,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
) {

    companion object {
        fun create(
            maintenanceFeeId: Long,
            fileName: String,
            fileUrl: String,
            fileSize: Long,
            contentType: String,
            storagePath: String,
        ): MaintenanceFeeAttachment {
            return MaintenanceFeeAttachment(
                maintenanceFeeId = maintenanceFeeId,
                fileName = fileName,
                fileUrl = fileUrl,
                fileSize = fileSize,
                contentType = contentType,
                storagePath = storagePath,
            )
        }
    }
}
