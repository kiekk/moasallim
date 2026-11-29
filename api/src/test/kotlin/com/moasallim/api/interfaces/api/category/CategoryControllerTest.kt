package com.moasallim.api.interfaces.api.category

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.category.request.CategoryUpdateRequest
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class CategoryControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
) : E2ETest() {

    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val book = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id
    }

    @Test
    @DisplayName("카테고리를 생성할 수 있다")
    fun create() {
        performPost(
            "/api/v1/budget-books/$bookId/categories",
            CategoryCreateRequest("커스텀", CategoryType.EXPENSE, "star", "#FF0000", 100)
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.name").value("커스텀"))
            .andExpect(jsonPath("$.data.type").value("EXPENSE"))
            .andExpect(jsonPath("$.data.icon").value("star"))
    }

    @Test
    @DisplayName("전체 카테고리 목록을 조회할 수 있다")
    fun getCategories() {
        performGet("/api/v1/budget-books/$bookId/categories")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(15))
    }

    @Test
    @DisplayName("타입별 카테고리를 조회할 수 있다")
    fun getCategoriesByType() {
        performGet("/api/v1/budget-books/$bookId/categories?type=EXPENSE")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(10))
    }

    @Test
    @DisplayName("카테고리를 수정할 수 있다")
    fun update() {
        // given
        val result = performPost(
            "/api/v1/budget-books/$bookId/categories",
            CategoryCreateRequest("원래", CategoryType.EXPENSE)
        ).andReturn()
        val categoryId = objectMapper.readTree(result.response.contentAsString)["data"]["id"].asLong()

        // when & then
        performPatch(
            "/api/v1/budget-books/$bookId/categories/$categoryId",
            CategoryUpdateRequest("수정됨", "edit", "#00FF00", 5)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.name").value("수정됨"))
            .andExpect(jsonPath("$.data.icon").value("edit"))
    }

    @Test
    @DisplayName("카테고리를 비활성화할 수 있다")
    fun deactivate() {
        // given
        val result = performPost(
            "/api/v1/budget-books/$bookId/categories",
            CategoryCreateRequest("삭제대상", CategoryType.EXPENSE)
        ).andReturn()
        val categoryId = objectMapper.readTree(result.response.contentAsString)["data"]["id"].asLong()

        // when & then
        performDelete("/api/v1/budget-books/$bookId/categories/$categoryId")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.isActive").value(false))
    }
}
