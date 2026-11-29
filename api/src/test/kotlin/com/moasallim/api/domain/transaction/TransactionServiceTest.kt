package com.moasallim.api.domain.transaction

import com.moasallim.api.domain.budgetbook.*
import com.moasallim.api.domain.category.Category
import com.moasallim.api.domain.category.CategoryRepository
import com.moasallim.api.domain.category.CategoryType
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
import org.springframework.data.domain.PageRequest
import java.time.LocalDate

class TransactionServiceTest @Autowired constructor(
    private val transactionService: TransactionService,
    private val memberRepository: MemberRepository,
    private val budgetBookRepository: BudgetBookRepository,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
    private val categoryRepository: CategoryRepository,
) : IntegrationTest() {

    private var bookId: Long = 0L
    private var bookMemberId: Long = 0L
    private var categoryId: Long = 0L

    @BeforeEach
    fun setUp() {
        val member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookRepository.save(BudgetBook.create("테스트 가계부", null, member.id!!))
        bookId = book.id!!

        val bookMember = budgetBookMemberRepository.save(BudgetBookMember.createOwner(bookId, member.id!!, "테스트"))
        bookMemberId = bookMember.id!!

        val category = categoryRepository.save(Category.create(bookId, "식비", CategoryType.EXPENSE, "utensils"))
        categoryId = category.id!!
    }

    @Test
    @DisplayName("거래 내역을 생성할 수 있다")
    fun create() {
        // when
        val tx = transactionService.create(
            budgetBookId = bookId,
            categoryId = categoryId,
            memberId = bookMemberId,
            type = TransactionType.EXPENSE,
            amount = 15000,
            description = "점심 식사",
            transactionDate = LocalDate.of(2025, 1, 15),
            paymentType = null,
            paymentDetail = null,
            accountNumber = null,
        )

        // then
        assertThat(tx.id).isNotNull()
        assertThat(tx.amount).isEqualTo(15000)
        assertThat(tx.type).isEqualTo(TransactionType.EXPENSE)
        assertThat(tx.description).isEqualTo("점심 식사")
    }

    @Test
    @DisplayName("거래 내역을 수정할 수 있다")
    fun update() {
        // given
        val tx = transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 15000, "점심", LocalDate.now(), null, null, null)

        // when
        val updated = transactionService.update(tx.id!!, categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "저녁", LocalDate.now(), null, null, null)

        // then
        assertThat(updated.amount).isEqualTo(20000)
        assertThat(updated.description).isEqualTo("저녁")
    }

    @Test
    @DisplayName("거래 내역을 삭제할 수 있다")
    fun delete() {
        // given
        val tx = transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 15000, "점심", LocalDate.now(), null, null, null)

        // when
        transactionService.delete(tx.id!!)

        // then
        assertThatThrownBy { transactionService.getById(tx.id!!) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.TRANSACTION_NOT_FOUND)
    }

    @Test
    @DisplayName("기간별 금액 합계를 조회할 수 있다")
    fun sumAmount() {
        // given
        val date = LocalDate.of(2025, 1, 15)
        transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 10000, "식사1", date, null, null, null)
        transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "식사2", date, null, null, null)
        transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 30000, "식사3", date, null, null, null)

        // when
        val sum = transactionService.sumAmount(bookId, TransactionType.EXPENSE, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31))

        // then
        assertThat(sum).isEqualTo(60000)
    }

    @Test
    @DisplayName("필터로 거래 내역을 조회할 수 있다")
    fun getWithFilters() {
        // given
        transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 10000, "1월", LocalDate.of(2025, 1, 15), null, null, null)
        transactionService.create(bookId, categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "2월", LocalDate.of(2025, 2, 15), null, null, null)

        // when
        val result = transactionService.getByBudgetBookIdWithFilters(
            budgetBookId = bookId,
            startDate = LocalDate.of(2025, 1, 1),
            endDate = LocalDate.of(2025, 1, 31),
            type = null,
            categoryId = null,
            memberId = null,
            pageable = PageRequest.of(0, 10),
        )

        // then
        assertThat(result.content).hasSize(1)
        assertThat(result.content[0].description).isEqualTo("1월")
    }
}
