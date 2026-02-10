package com.moasallim.api.domain.budgetbook

import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.IntegrationTest
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.error.ErrorType
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class BudgetBookServiceTest @Autowired constructor(
    private val budgetBookService: BudgetBookService,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private lateinit var owner: Member
    private lateinit var otherMember: Member

    @BeforeEach
    fun setUp() {
        owner = memberRepository.save(
            Member(email = "owner@test.com", nickname = "소유자", provider = OAuthProvider.GOOGLE, providerId = "owner-1", role = Role.USER)
        )
        otherMember = memberRepository.save(
            Member(email = "other@test.com", nickname = "다른유저", provider = OAuthProvider.GOOGLE, providerId = "other-1", role = Role.USER)
        )
    }

    @Test
    @DisplayName("가계부를 생성할 수 있다")
    fun create() {
        // when
        val book = budgetBookService.create("우리집 가계부", "가족용", owner.id!!)

        // then
        assertThat(book.id).isNotNull()
        assertThat(book.name).isEqualTo("우리집 가계부")
        assertThat(book.ownerId).isEqualTo(owner.id)
        assertThat(book.inviteCode).hasSize(12)
    }

    @Test
    @DisplayName("가계부를 조회할 수 있다")
    fun getById() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)

        // when
        val found = budgetBookService.getById(book.id!!)

        // then
        assertThat(found.name).isEqualTo("테스트")
    }

    @Test
    @DisplayName("존재하지 않는 가계부 조회 시 예외가 발생한다")
    fun getByIdNotFound() {
        // when & then
        assertThatThrownBy { budgetBookService.getById(999999L) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_NOT_FOUND)
    }

    @Test
    @DisplayName("소유자가 가계부를 수정할 수 있다")
    fun update() {
        // given
        val book = budgetBookService.create("원래 이름", null, owner.id!!)

        // when
        val updated = budgetBookService.update(book.id!!, "수정된 이름", "설명 추가", owner.id!!)

        // then
        assertThat(updated.name).isEqualTo("수정된 이름")
        assertThat(updated.description).isEqualTo("설명 추가")
    }

    @Test
    @DisplayName("소유자가 아닌 사용자가 수정 시 예외가 발생한다")
    fun updateByNonOwner() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)

        // when & then
        assertThatThrownBy { budgetBookService.update(book.id!!, "변경", null, otherMember.id!!) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_OWNER_ONLY)
    }

    @Test
    @DisplayName("멤버를 추가하고 조회할 수 있다")
    fun addAndGetMembers() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)
        budgetBookService.addOwner(book.id!!, owner.id!!, "소유자")
        budgetBookService.addMember(book.id!!, otherMember.id!!, "멤버")

        // when
        val members = budgetBookService.getMembers(book.id!!)

        // then
        assertThat(members).hasSize(2)
    }

    @Test
    @DisplayName("이미 참여 중인 가계부에 다시 참여하면 예외가 발생한다")
    fun addDuplicateMember() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)
        budgetBookService.addOwner(book.id!!, owner.id!!, "소유자")

        // when & then
        assertThatThrownBy { budgetBookService.addMember(book.id!!, owner.id!!, "중복") }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_ALREADY_MEMBER)
    }

    @Test
    @DisplayName("소유자가 멤버를 제거할 수 있다")
    fun removeMember() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)
        budgetBookService.addOwner(book.id!!, owner.id!!, "소유자")
        budgetBookService.addMember(book.id!!, otherMember.id!!, "멤버")

        // when
        budgetBookService.removeMember(book.id!!, otherMember.id!!, owner.id!!)

        // then
        val members = budgetBookService.getMembers(book.id!!)
        assertThat(members).hasSize(1)
    }

    @Test
    @DisplayName("소유자는 탈퇴할 수 없다")
    fun ownerCannotLeave() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)
        budgetBookService.addOwner(book.id!!, owner.id!!, "소유자")

        // when & then
        assertThatThrownBy { budgetBookService.leave(book.id!!, owner.id!!) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.BUDGET_BOOK_OWNER_CANNOT_LEAVE)
    }

    @Test
    @DisplayName("일반 멤버는 탈퇴할 수 있다")
    fun memberCanLeave() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)
        budgetBookService.addOwner(book.id!!, owner.id!!, "소유자")
        budgetBookService.addMember(book.id!!, otherMember.id!!, "멤버")

        // when
        budgetBookService.leave(book.id!!, otherMember.id!!)

        // then
        val members = budgetBookService.getMembers(book.id!!)
        assertThat(members).hasSize(1)
    }

    @Test
    @DisplayName("초대 코드로 가계부를 조회할 수 있다")
    fun getByInviteCode() {
        // given
        val book = budgetBookService.create("테스트", null, owner.id!!)

        // when
        val found = budgetBookService.getByInviteCode(book.inviteCode)

        // then
        assertThat(found.id).isEqualTo(book.id)
    }

    @Test
    @DisplayName("유효하지 않은 초대 코드로 조회 시 예외가 발생한다")
    fun getByInvalidInviteCode() {
        // when & then
        assertThatThrownBy { budgetBookService.getByInviteCode("INVALID_CODE") }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.INVALID_INVITE_CODE)
    }
}
