package com.moasallim.api.domain.category

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class CategoryTest {

    @Test
    @DisplayName("카테고리를 생성할 수 있다")
    fun create() {
        // when
        val category = Category.create(
            budgetBookId = 1L,
            name = "식비",
            type = CategoryType.EXPENSE,
            icon = "utensils",
            color = "#FF0000",
            sortOrder = 0,
        )

        // then
        assertThat(category.name).isEqualTo("식비")
        assertThat(category.type).isEqualTo(CategoryType.EXPENSE)
        assertThat(category.icon).isEqualTo("utensils")
        assertThat(category.color).isEqualTo("#FF0000")
        assertThat(category.isActive).isTrue()
    }

    @Test
    @DisplayName("카테고리 정보를 수정할 수 있다")
    fun update() {
        // given
        val category = Category.create(1L, "식비", CategoryType.EXPENSE)

        // when
        category.update("외식비", "fork-knife", "#00FF00", 1)

        // then
        assertThat(category.name).isEqualTo("외식비")
        assertThat(category.icon).isEqualTo("fork-knife")
        assertThat(category.color).isEqualTo("#00FF00")
        assertThat(category.sortOrder).isEqualTo(1)
    }

    @Test
    @DisplayName("카테고리를 비활성화할 수 있다")
    fun deactivate() {
        // given
        val category = Category.create(1L, "식비", CategoryType.EXPENSE)
        assertThat(category.isActive).isTrue()

        // when
        category.deactivate()

        // then
        assertThat(category.isActive).isFalse()
    }

    @Test
    @DisplayName("기본 카테고리가 15개이다")
    fun defaultCategories() {
        // when
        val defaults = DefaultCategories.all()

        // then
        assertThat(defaults).hasSize(15)
        assertThat(defaults.filter { it.second == CategoryType.EXPENSE }).hasSize(10)
        assertThat(defaults.filter { it.second == CategoryType.INCOME }).hasSize(5)
    }
}
