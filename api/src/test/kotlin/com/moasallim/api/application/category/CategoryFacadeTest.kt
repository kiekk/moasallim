package com.moasallim.api.application.category

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.category.request.CategoryCreateRequest
import com.moasallim.api.application.category.request.CategoryUpdateRequest
import com.moasallim.api.domain.category.CategoryType
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.IntegrationTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class CategoryFacadeTest @Autowired constructor(
    private val categoryFacade: CategoryFacade,
    private val budgetBookFacade: BudgetBookFacade,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private lateinit var member: Member
    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookFacade.create(member.id!!, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id
    }

    @Test
    @DisplayName("카테고리를 생성할 수 있다")
    fun create() {
        // when
        val response = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("커스텀 카테고리", CategoryType.EXPENSE, "star", "#FF0000", 100)
        )

        // then
        assertThat(response.id).isNotNull()
        assertThat(response.name).isEqualTo("커스텀 카테고리")
        assertThat(response.type).isEqualTo("EXPENSE")
        assertThat(response.icon).isEqualTo("star")
    }

    @Test
    @DisplayName("전체 카테고리 목록을 조회할 수 있다")
    fun getCategories() {
        // when (기본 카테고리 15개가 이미 생성됨)
        val categories = categoryFacade.getCategories(bookId, member.id!!, null)

        // then
        assertThat(categories).hasSize(15)
    }

    @Test
    @DisplayName("타입별 카테고리 목록을 조회할 수 있다")
    fun getCategoriesByType() {
        // when
        val expenses = categoryFacade.getCategories(bookId, member.id!!, CategoryType.EXPENSE)
        val incomes = categoryFacade.getCategories(bookId, member.id!!, CategoryType.INCOME)

        // then
        assertThat(expenses).hasSize(10)
        assertThat(incomes).hasSize(5)
    }

    @Test
    @DisplayName("카테고리를 수정할 수 있다")
    fun update() {
        // given
        val created = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("원래이름", CategoryType.EXPENSE)
        )

        // when
        val updated = categoryFacade.update(
            bookId, created.id, member.id!!,
            CategoryUpdateRequest("수정이름", "edit-icon", "#00FF00", 5)
        )

        // then
        assertThat(updated.name).isEqualTo("수정이름")
        assertThat(updated.icon).isEqualTo("edit-icon")
        assertThat(updated.color).isEqualTo("#00FF00")
        assertThat(updated.sortOrder).isEqualTo(5)
    }

    @Test
    @DisplayName("카테고리를 비활성화할 수 있다")
    fun deactivate() {
        // given
        val created = categoryFacade.create(
            bookId, member.id!!,
            CategoryCreateRequest("삭제대상", CategoryType.EXPENSE)
        )

        // when
        val deactivated = categoryFacade.deactivate(bookId, created.id, member.id!!)

        // then
        assertThat(deactivated.isActive).isFalse()
    }
}
