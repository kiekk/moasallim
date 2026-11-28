package com.moasallim.api.domain.category

import com.moasallim.api.domain.budgetbook.BudgetBook
import com.moasallim.api.domain.budgetbook.BudgetBookRepository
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

class CategoryServiceTest @Autowired constructor(
    private val categoryService: CategoryService,
    private val budgetBookRepository: BudgetBookRepository,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        val book = budgetBookRepository.save(BudgetBook.create("테스트 가계부", null, member.id!!))
        bookId = book.id!!
    }

    @Test
    @DisplayName("카테고리를 생성할 수 있다")
    fun create() {
        // when
        val category = categoryService.create(bookId, "식비", CategoryType.EXPENSE, "utensils", "#FF0000", 0)

        // then
        assertThat(category.id).isNotNull()
        assertThat(category.name).isEqualTo("식비")
        assertThat(category.type).isEqualTo(CategoryType.EXPENSE)
    }

    @Test
    @DisplayName("중복 카테고리 생성 시 예외가 발생한다")
    fun createDuplicate() {
        // given
        categoryService.create(bookId, "식비", CategoryType.EXPENSE, null, null, 0)

        // when & then
        assertThatThrownBy { categoryService.create(bookId, "식비", CategoryType.EXPENSE, null, null, 0) }
            .isInstanceOf(CoreException::class.java)
            .extracting("errorType")
            .isEqualTo(ErrorType.CATEGORY_ALREADY_EXISTS)
    }

    @Test
    @DisplayName("같은 이름이라도 타입이 다르면 생성할 수 있다")
    fun createSameNameDifferentType() {
        // given
        categoryService.create(bookId, "기타", CategoryType.EXPENSE, null, null, 0)

        // when
        val income = categoryService.create(bookId, "기타", CategoryType.INCOME, null, null, 0)

        // then
        assertThat(income.id).isNotNull()
        assertThat(income.type).isEqualTo(CategoryType.INCOME)
    }

    @Test
    @DisplayName("기본 카테고리를 생성할 수 있다")
    fun createDefaultCategories() {
        // when
        categoryService.createDefaultCategories(bookId)

        // then
        val all = categoryService.getAllByBudgetBookId(bookId)
        assertThat(all).hasSize(15)

        val expenses = categoryService.getAllByBudgetBookIdAndType(bookId, CategoryType.EXPENSE)
        assertThat(expenses).hasSize(10)

        val incomes = categoryService.getAllByBudgetBookIdAndType(bookId, CategoryType.INCOME)
        assertThat(incomes).hasSize(5)
    }

    @Test
    @DisplayName("카테고리를 비활성화할 수 있다")
    fun deactivate() {
        // given
        val category = categoryService.create(bookId, "식비", CategoryType.EXPENSE, null, null, 0)

        // when
        val deactivated = categoryService.deactivate(category.id!!)

        // then
        assertThat(deactivated.isActive).isFalse()
    }

    @Test
    @DisplayName("카테고리 정보를 수정할 수 있다")
    fun update() {
        // given
        val category = categoryService.create(bookId, "식비", CategoryType.EXPENSE, null, null, 0)

        // when
        val updated = categoryService.update(category.id!!, "외식비", "fork-knife", "#00FF00", 1)

        // then
        assertThat(updated.name).isEqualTo("외식비")
        assertThat(updated.icon).isEqualTo("fork-knife")
    }

    @Test
    @DisplayName("카테고리 목록은 정렬 순서대로 나온다")
    fun listInSortOrder() {
        // given
        categoryService.create(bookId, "셋째", CategoryType.EXPENSE, null, null, 2)
        categoryService.create(bookId, "첫째", CategoryType.EXPENSE, null, null, 0)
        categoryService.create(bookId, "둘째", CategoryType.EXPENSE, null, null, 1)

        // when
        val names = categoryService.getAllByBudgetBookIdAndType(bookId, CategoryType.EXPENSE).map { it.name }

        // then
        assertThat(names).containsExactly("첫째", "둘째", "셋째")
    }
}
