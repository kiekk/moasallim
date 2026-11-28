package com.moasallim.api.infrastructure.maintenancefee

import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachment
import org.springframework.data.jpa.repository.JpaRepository

interface MaintenanceFeeAttachmentJpaRepository : JpaRepository<MaintenanceFeeAttachment, Long> {
    fun findAllByMaintenanceFeeId(maintenanceFeeId: Long): List<MaintenanceFeeAttachment>
}
