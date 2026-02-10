package com.moasallim.api.application.transaction

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.category.CategoryFacade
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.transaction.request.TransactionCreateRequest
import com.moasallim.api.application.transaction.request.TransactionUpdateRequest
import com.moasallim.api.domain.budgetbook.BudgetBookMemberRepository
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate

class TransactionFacadeTest @Autowired constructor(
    private val transactionFacade: TransactionFacade,
    private val budgetBookFacade: BudgetBookFacade,
    private val categoryFacade: CategoryFacade,
    private val memberRepository: MemberRepository,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
) : IntegrationTest() {

    private lateinit var member: Member
    private var bookId: Long = 0L
    private var bookMemberId: Long = 0L
    private var categoryId: Long = 0L

    @BeforeEach
    fun setUp() {
        member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookFacade.create(member.id!!, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id

        val bookMember = budgetBookMemberRepository.findAllByBudgetBookId(bookId).first()
        bookMemberId = bookMember.id!!

        val category = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("테스트 카테고리", CategoryType.EXPENSE, "test", null, 0)
        )
        categoryId = category.id
    }

    @Test
    @DisplayName("거래 내역을 생성할 수 있다")
    fun create() {
        // when
        val response = transactionFacade.create(
            bookId, member.id!!,
            TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 15000, "점심 식사", LocalDate.of(2025, 1, 15))
        )

        // then
        assertThat(response.id).isNotNull()
        assertThat(response.amount).isEqualTo(15000)
        assertThat(response.type).isEqualTo("EXPENSE")
        assertThat(response.description).isEqualTo("점심 식사")
        assertThat(response.categoryName).isEqualTo("테스트 카테고리")
        assertThat(response.memberNickname).isEqualTo("테스트")
    }

    @Test
    @DisplayName("거래 내역 목록을 페이지로 조회할 수 있다")
    fun getTransactions() {
        // given
        transactionFacade.create(bookId, member.id!!, TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 10000, "1월", LocalDate.of(2025, 1, 15)))
        transactionFacade.create(bookId, member.id!!, TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "2월", LocalDate.of(2025, 2, 15)))

        // when
        val result = transactionFacade.getTransactions(bookId, member.id!!, 2025, 1, null, null, null, 0, 10)

        // then
        assertThat(result.content).hasSize(1)
        assertThat(result.content[0].description).isEqualTo("1월")
        assertThat(result.totalElements).isEqualTo(1)
    }

    @Test
    @DisplayName("거래 내역을 수정할 수 있다")
    fun update() {
        // given
        val created = transactionFacade.create(
            bookId, member.id!!,
            TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 15000, "점심", LocalDate.now())
        )

        // when
        val updated = transactionFacade.update(
            bookId, created.id, member.id!!,
            TransactionUpdateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "저녁", LocalDate.now())
        )

        // then
        assertThat(updated.amount).isEqualTo(20000)
        assertThat(updated.description).isEqualTo("저녁")
    }

    @Test
    @DisplayName("거래 내역을 삭제할 수 있다")
    fun delete() {
        // given
        val created = transactionFacade.create(
            bookId, member.id!!,
            TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 15000, "삭제대상", LocalDate.now())
        )

        // when
        transactionFacade.delete(bookId, created.id, member.id!!)

        // then
        val result = transactionFacade.getTransactions(bookId, member.id!!, null, null, null, null, null, 0, 10)
        assertThat(result.content).isEmpty()
    }
}
