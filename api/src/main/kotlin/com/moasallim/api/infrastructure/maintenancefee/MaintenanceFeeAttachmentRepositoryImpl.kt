package com.moasallim.api.infrastructure.maintenancefee

import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachment
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachmentRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class MaintenanceFeeAttachmentRepositoryImpl(
    private val maintenanceFeeAttachmentJpaRepository: MaintenanceFeeAttachmentJpaRepository,
) : MaintenanceFeeAttachmentRepository {

    override fun findById(id: Long): MaintenanceFeeAttachment? {
        return maintenanceFeeAttachmentJpaRepository.findByIdOrNull(id)
    }

    override fun findAllByMaintenanceFeeId(maintenanceFeeId: Long): List<MaintenanceFeeAttachment> {
        return maintenanceFeeAttachmentJpaRepository.findAllByMaintenanceFeeId(maintenanceFeeId)
    }

    override fun save(attachment: MaintenanceFeeAttachment): MaintenanceFeeAttachment {
        return maintenanceFeeAttachmentJpaRepository.save(attachment)
    }

    override fun deleteById(id: Long) {
        maintenanceFeeAttachmentJpaRepository.deleteById(id)
    }
}
