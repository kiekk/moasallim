package com.moasallim.api.domain.budgetbook

import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class BudgetBookService(
    private val budgetBookRepository: BudgetBookRepository,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
) {

    fun getById(id: Long): BudgetBook {
        return budgetBookRepository.findById(id)
            ?: throw CoreException(ErrorType.BUDGET_BOOK_NOT_FOUND)
    }

    fun getByInviteCode(inviteCode: String): BudgetBook {
        return budgetBookRepository.findByInviteCode(inviteCode)
            ?: throw CoreException(ErrorType.INVALID_INVITE_CODE)
    }

    fun getMyBudgetBooks(memberId: Long): List<BudgetBook> {
        val bookMembers = budgetBookMemberRepository.findAllByMemberId(memberId)
        return bookMembers.mapNotNull { budgetBookRepository.findById(it.budgetBookId) }
    }

    @Transactional
    fun create(name: String, description: String?, ownerId: Long): BudgetBook {
        val budgetBook = BudgetBook.create(name, description, ownerId)
        return budgetBookRepository.save(budgetBook)
    }

    @Transactional
    fun update(id: Long, name: String, description: String?, memberId: Long): BudgetBook {
        val budgetBook = getById(id)
        validateOwner(budgetBook, memberId)
        budgetBook.update(name, description)
        return budgetBook
    }

    @Transactional
    fun delete(id: Long, memberId: Long) {
        val budgetBook = getById(id)
        validateOwner(budgetBook, memberId)
        budgetBookMemberRepository.deleteAllByBudgetBookId(id)
        budgetBookRepository.deleteById(id)
    }

    fun validateOwnership(budgetBookId: Long, memberId: Long) {
        validateOwner(getById(budgetBookId), memberId)
    }

    @Transactional
    fun regenerateInviteCode(budgetBookId: Long, memberId: Long): String {
        val budgetBook = getById(budgetBookId)
        validateOwner(budgetBook, memberId)
        return budgetBook.regenerateInviteCode()
    }

    fun validateMembership(budgetBookId: Long, memberId: Long): BudgetBookMember {
        return budgetBookMemberRepository.findByBudgetBookIdAndMemberId(budgetBookId, memberId)
            ?: throw CoreException(ErrorType.BUDGET_BOOK_ACCESS_DENIED)
    }

    fun validateOwner(budgetBook: BudgetBook, memberId: Long) {
        if (!budgetBook.isOwnedBy(memberId)) {
            throw CoreException(ErrorType.BUDGET_BOOK_OWNER_ONLY)
        }
    }

    fun getMembers(budgetBookId: Long): List<BudgetBookMember> {
        return budgetBookMemberRepository.findAllByBudgetBookId(budgetBookId)
    }

    fun getBudgetBookMemberById(id: Long): BudgetBookMember {
        return budgetBookMemberRepository.findById(id)
            ?: throw CoreException(ErrorType.BUDGET_BOOK_MEMBER_NOT_FOUND)
    }

    /** bookMemberId(budget_book_members.id)가 이 가계부의 멤버인지 확인한다. */
    fun validateBookMember(budgetBookId: Long, bookMemberId: Long) {
        val bookMember = budgetBookMemberRepository.findById(bookMemberId)
        if (bookMember == null || bookMember.budgetBookId != budgetBookId) {
            throw CoreException(ErrorType.BUDGET_BOOK_MEMBER_NOT_FOUND)
        }
    }

    @Transactional
    fun addOwner(budgetBookId: Long, memberId: Long, nickname: String?): BudgetBookMember {
        val bookMember = BudgetBookMember.createOwner(budgetBookId, memberId, nickname)
        return budgetBookMemberRepository.save(bookMember)
    }

    @Transactional
    fun addMember(budgetBookId: Long, memberId: Long, nickname: String?): BudgetBookMember {
        if (budgetBookMemberRepository.existsByBudgetBookIdAndMemberId(budgetBookId, memberId)) {
            throw CoreException(ErrorType.BUDGET_BOOK_ALREADY_MEMBER)
        }
        val bookMember = BudgetBookMember.createMember(budgetBookId, memberId, nickname)
        return budgetBookMemberRepository.save(bookMember)
    }

    @Transactional
    fun removeMember(budgetBookId: Long, targetMemberId: Long, requesterId: Long) {
        val budgetBook = getById(budgetBookId)
        validateOwner(budgetBook, requesterId)

        val bookMember = budgetBookMemberRepository.findByBudgetBookIdAndMemberId(budgetBookId, targetMemberId)
            ?: throw CoreException(ErrorType.BUDGET_BOOK_MEMBER_NOT_FOUND)

        if (bookMember.isOwner()) {
            throw CoreException(ErrorType.BUDGET_BOOK_OWNER_CANNOT_LEAVE)
        }

        budgetBookMemberRepository.deleteById(bookMember.id!!)
    }

    @Transactional
    fun leave(budgetBookId: Long, memberId: Long) {
        val bookMember = budgetBookMemberRepository.findByBudgetBookIdAndMemberId(budgetBookId, memberId)
            ?: throw CoreException(ErrorType.BUDGET_BOOK_MEMBER_NOT_FOUND)

        if (bookMember.isOwner()) {
            throw CoreException(ErrorType.BUDGET_BOOK_OWNER_CANNOT_LEAVE)
        }

        budgetBookMemberRepository.deleteById(bookMember.id!!)
    }
}
