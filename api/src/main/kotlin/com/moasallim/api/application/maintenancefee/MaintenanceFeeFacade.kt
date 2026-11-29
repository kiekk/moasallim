package com.moasallim.api.application.maintenancefee

import com.moasallim.api.application.maintenancefee.request.MaintenanceFeeCreateRequest
import com.moasallim.api.application.maintenancefee.request.MaintenanceFeeUpdateRequest
import com.moasallim.api.application.maintenancefee.response.AttachmentResponse
import com.moasallim.api.application.maintenancefee.response.MaintenanceFeeResponse
import com.moasallim.api.domain.budgetbook.BudgetBookService
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachment
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeAttachmentRepository
import com.moasallim.api.domain.maintenancefee.MaintenanceFeeService
import com.moasallim.api.domain.storage.FileStorageService
import com.moasallim.api.support.config.SupabaseProperties
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Transactional(readOnly = true)
class MaintenanceFeeFacade(
    private val maintenanceFeeService: MaintenanceFeeService,
    private val maintenanceFeeAttachmentRepository: MaintenanceFeeAttachmentRepository,
    private val budgetBookService: BudgetBookService,
    private val fileStorageService: FileStorageService,
    private val supabaseProperties: SupabaseProperties,
) {

    @Transactional
    fun create(bookId: Long, memberId: Long, request: MaintenanceFeeCreateRequest): MaintenanceFeeResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val fee = maintenanceFeeService.create(
            budgetBookId = bookId,
            year = request.year,
            month = request.month,
            amount = request.amount,
            paidDate = request.paidDate,
            notes = request.notes,
        )
        val attachments = maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(fee.id!!)
        return MaintenanceFeeResponse.from(fee, attachments)
    }

    fun getByYear(bookId: Long, memberId: Long, year: Int): List<MaintenanceFeeResponse> {
        budgetBookService.validateMembership(bookId, memberId)
        val fees = maintenanceFeeService.getByBudgetBookIdAndYear(bookId, year)
        return fees.map { fee ->
            val attachments = maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(fee.id!!)
            MaintenanceFeeResponse.from(fee, attachments)
        }
    }

    fun getById(bookId: Long, feeId: Long, memberId: Long): MaintenanceFeeResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val fee = maintenanceFeeService.getById(feeId)
        val attachments = maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(fee.id!!)
        return MaintenanceFeeResponse.from(fee, attachments)
    }

    @Transactional
    fun update(bookId: Long, feeId: Long, memberId: Long, request: MaintenanceFeeUpdateRequest): MaintenanceFeeResponse {
        budgetBookService.validateMembership(bookId, memberId)
        val fee = maintenanceFeeService.update(
            id = feeId,
            amount = request.amount,
            paidDate = request.paidDate,
            notes = request.notes,
        )
        val attachments = maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(fee.id!!)
        return MaintenanceFeeResponse.from(fee, attachments)
    }

    @Transactional
    fun delete(bookId: Long, feeId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        val attachments = maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(feeId)
        attachments.forEach { attachment ->
            fileStorageService.delete(supabaseProperties.bucket, attachment.storagePath)
            maintenanceFeeAttachmentRepository.deleteById(attachment.id!!)
        }
        maintenanceFeeService.delete(feeId)
    }

    @Transactional
    fun uploadAttachment(
        bookId: Long,
        feeId: Long,
        memberId: Long,
        fileName: String,
        data: ByteArray,
        contentType: String,
        fileSize: Long,
    ): AttachmentResponse {
        budgetBookService.validateMembership(bookId, memberId)
        maintenanceFeeService.getById(feeId)

        val extension = fileName.substringAfterLast('.', "")
        val storagePath = if (extension.isNotEmpty()) {
            "maintenance-fees/$bookId/$feeId/${UUID.randomUUID()}.$extension"
        } else {
            "maintenance-fees/$bookId/$feeId/${UUID.randomUUID()}"
        }

        val fileUrl = fileStorageService.upload(supabaseProperties.bucket, storagePath, data, contentType)

        val attachment = MaintenanceFeeAttachment.create(
            maintenanceFeeId = feeId,
            fileName = fileName,
            fileUrl = fileUrl,
            fileSize = fileSize,
            contentType = contentType,
            storagePath = storagePath,
        )
        val saved = maintenanceFeeAttachmentRepository.save(attachment)
        return AttachmentResponse.from(saved)
    }

    @Transactional
    fun deleteAttachment(bookId: Long, feeId: Long, attachmentId: Long, memberId: Long) {
        budgetBookService.validateMembership(bookId, memberId)
        val attachment = maintenanceFeeAttachmentRepository.findById(attachmentId)
            ?: return
        fileStorageService.delete(supabaseProperties.bucket, attachment.storagePath)
        maintenanceFeeAttachmentRepository.deleteById(attachmentId)
    }

    /** 가계부 삭제용. 권한 확인은 호출하는 쪽에서 끝낸 뒤에 부른다. */
    @Transactional
    fun deleteAllByBudgetBookId(bookId: Long) {
        maintenanceFeeService.getAllByBudgetBookId(bookId).forEach { fee ->
            maintenanceFeeAttachmentRepository.findAllByMaintenanceFeeId(fee.id!!).forEach { attachment ->
                fileStorageService.delete(supabaseProperties.bucket, attachment.storagePath)
                maintenanceFeeAttachmentRepository.deleteById(attachment.id!!)
            }
        }
        maintenanceFeeService.deleteAllByBudgetBookId(bookId)
    }
}
