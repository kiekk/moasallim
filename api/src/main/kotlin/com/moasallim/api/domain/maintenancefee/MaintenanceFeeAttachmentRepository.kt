package com.moasallim.api.domain.maintenancefee

interface MaintenanceFeeAttachmentRepository {
    fun findById(id: Long): MaintenanceFeeAttachment?
    fun findAllByMaintenanceFeeId(maintenanceFeeId: Long): List<MaintenanceFeeAttachment>
    fun save(attachment: MaintenanceFeeAttachment): MaintenanceFeeAttachment
    fun deleteById(id: Long)
}
