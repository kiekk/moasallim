package com.moasallim.api.domain.budgetbook

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class BudgetBookTest {

    @Test
    @DisplayName("가계부를 생성할 수 있다")
    fun create() {
        // when
        val book = BudgetBook.create("우리집 가계부", "가족 공유용", 1L)

        // then
        assertThat(book.name).isEqualTo("우리집 가계부")
        assertThat(book.description).isEqualTo("가족 공유용")
        assertThat(book.ownerId).isEqualTo(1L)
        assertThat(book.inviteCode).isNotBlank()
        assertThat(book.inviteCode).hasSize(12)
    }

    @Test
    @DisplayName("소유자 여부를 확인할 수 있다")
    fun isOwnedBy() {
        // given
        val book = BudgetBook.create("테스트", null, 1L)

        // then
        assertThat(book.isOwnedBy(1L)).isTrue()
        assertThat(book.isOwnedBy(2L)).isFalse()
    }

    @Test
    @DisplayName("가계부 정보를 수정할 수 있다")
    fun update() {
        // given
        val book = BudgetBook.create("원래 이름", "원래 설명", 1L)

        // when
        book.update("수정된 이름", "수정된 설명")

        // then
        assertThat(book.name).isEqualTo("수정된 이름")
        assertThat(book.description).isEqualTo("수정된 설명")
    }

    @Test
    @DisplayName("초대 코드를 재발급할 수 있다")
    fun regenerateInviteCode() {
        // given
        val book = BudgetBook.create("테스트", null, 1L)
        val oldCode = book.inviteCode

        // when
        val newCode = book.regenerateInviteCode()

        // then
        assertThat(newCode).isNotEqualTo(oldCode)
        assertThat(newCode).hasSize(12)
    }
}
