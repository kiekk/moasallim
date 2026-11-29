package com.moasallim.api.interfaces.api.transaction

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.category.CategoryFacade
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.transaction.request.TransactionCreateRequest
import com.moasallim.api.application.transaction.request.TransactionUpdateRequest
import com.moasallim.api.domain.budgetbook.BudgetBookMemberRepository
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.domain.transaction.TransactionType
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDate

class TransactionControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
    private val categoryFacade: CategoryFacade,
    private val budgetBookMemberRepository: BudgetBookMemberRepository,
) : E2ETest() {

    private var bookId: Long = 0L
    private var bookMemberId: Long = 0L
    private var categoryId: Long = 0L

    @BeforeEach
    fun setUp() {
        val book = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id

        val bookMember = budgetBookMemberRepository.findAllByBudgetBookId(bookId).first()
        bookMemberId = bookMember.id!!

        val category = categoryFacade.create(
            bookId, testMemberId,
            CategoryCreateRequest("테스트 카테고리", CategoryType.EXPENSE, null, null, 100)
        )
        categoryId = category.id
    }

    private fun createTransactionRequest(
        amount: Long = 15000,
        description: String = "점심 식사",
        date: LocalDate = LocalDate.of(2025, 1, 15),
    ) = TransactionCreateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, amount, description, date)

    @Test
    @DisplayName("거래 내역을 생성할 수 있다")
    fun create() {
        performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest())
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.amount").value(15000))
            .andExpect(jsonPath("$.data.type").value("EXPENSE"))
            .andExpect(jsonPath("$.data.description").value("점심 식사"))
            .andExpect(jsonPath("$.data.categoryName").value("테스트 카테고리"))
    }

    @Test
    @DisplayName("거래 내역 목록을 조회할 수 있다")
    fun getTransactions() {
        // given
        performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest(10000, "1월", LocalDate.of(2025, 1, 15)))
        performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest(20000, "2월", LocalDate.of(2025, 2, 15)))

        // when & then
        performGet("/api/v1/budget-books/$bookId/transactions?year=2025&month=1")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.content.length()").value(1))
            .andExpect(jsonPath("$.data.content[0].description").value("1월"))
            .andExpect(jsonPath("$.data.totalElements").value(1))
    }

    @Test
    @DisplayName("거래 내역을 상세 조회할 수 있다")
    fun getById() {
        // given
        val result = performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest()).andReturn()
        val txId = objectMapper.readTree(result.response.contentAsString)["data"]["id"].asLong()

        // when & then
        performGet("/api/v1/budget-books/$bookId/transactions/$txId")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(txId))
            .andExpect(jsonPath("$.data.amount").value(15000))
    }

    @Test
    @DisplayName("거래 내역을 수정할 수 있다")
    fun update() {
        // given
        val result = performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest()).andReturn()
        val txId = objectMapper.readTree(result.response.contentAsString)["data"]["id"].asLong()

        // when & then
        performPatch(
            "/api/v1/budget-books/$bookId/transactions/$txId",
            TransactionUpdateRequest(categoryId, bookMemberId, TransactionType.EXPENSE, 20000, "저녁", LocalDate.of(2025, 1, 15))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.amount").value(20000))
            .andExpect(jsonPath("$.data.description").value("저녁"))
    }

    @Test
    @DisplayName("거래 내역을 삭제할 수 있다")
    fun delete() {
        // given
        val result = performPost("/api/v1/budget-books/$bookId/transactions", createTransactionRequest()).andReturn()
        val txId = objectMapper.readTree(result.response.contentAsString)["data"]["id"].asLong()

        // when & then
        performDelete("/api/v1/budget-books/$bookId/transactions/$txId")
            .andExpect(status().isNoContent)
    }

    @Test
    @DisplayName("이 가계부의 멤버가 아닌 작성자로는 거래를 만들 수 없다")
    fun createWithMemberOutsideBook() {
        val otherBook = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("다른 가계부"))
        val otherBookMemberId = budgetBookMemberRepository.findAllByBudgetBookId(otherBook.id).first().id!!
        val request = TransactionCreateRequest(
            categoryId, otherBookMemberId, TransactionType.EXPENSE, 15000, "점심", LocalDate.of(2025, 1, 15),
        )

        performPost("/api/v1/budget-books/$bookId/transactions", request)
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.meta.errorCode").value("BUDGET_BOOK_MEMBER_NOT_FOUND"))
    }
}
