package com.moasallim.api.interfaces.api.budgetbook

import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.application.budgetbook.request.BudgetBookUpdateRequest
import com.moasallim.api.application.budgetbook.request.JoinByInviteCodeRequest
import com.moasallim.api.application.budgetbook.response.BudgetBookResponse
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class BudgetBookControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
    private val memberRepository: MemberRepository,
) : E2ETest() {

    private fun createBudgetBook(name: String = "테스트 가계부"): BudgetBookResponse {
        return budgetBookFacade.create(testMemberId, BudgetBookCreateRequest(name))
    }

    @Test
    @DisplayName("가계부를 생성할 수 있다")
    fun create() {
        performPost("/api/v1/budget-books", BudgetBookCreateRequest("우리집 가계부", "가족용"))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.name").value("우리집 가계부"))
            .andExpect(jsonPath("$.data.description").value("가족용"))
            .andExpect(jsonPath("$.data.ownerId").value(testMemberId))
            .andExpect(jsonPath("$.data.inviteCode").isNotEmpty)
    }

    @Test
    @DisplayName("내 가계부 목록을 조회할 수 있다")
    fun getMyBudgetBooks() {
        // given
        createBudgetBook("가계부1")
        createBudgetBook("가계부2")

        // when & then
        performGet("/api/v1/budget-books")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(2))
    }

    @Test
    @DisplayName("가계부를 상세 조회할 수 있다")
    fun getById() {
        // given
        val book = createBudgetBook()

        // when & then
        performGet("/api/v1/budget-books/${book.id}")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(book.id))
            .andExpect(jsonPath("$.data.name").value("테스트 가계부"))
    }

    @Test
    @DisplayName("가계부를 수정할 수 있다")
    fun update() {
        // given
        val book = createBudgetBook()

        // when & then
        performPatch("/api/v1/budget-books/${book.id}", BudgetBookUpdateRequest("수정된 이름", "설명"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.name").value("수정된 이름"))
            .andExpect(jsonPath("$.data.description").value("설명"))
    }

    @Test
    @DisplayName("가계부를 삭제할 수 있다")
    fun delete() {
        // given
        val book = createBudgetBook()

        // when & then
        performDelete("/api/v1/budget-books/${book.id}")
            .andExpect(status().isNoContent)
    }

    @Test
    @DisplayName("멤버 목록을 조회할 수 있다")
    fun getMembers() {
        // given
        val book = createBudgetBook()

        // when & then
        performGet("/api/v1/budget-books/${book.id}/members")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].role").value("OWNER"))
    }

    @Test
    @DisplayName("초대 코드로 가계부에 참여할 수 있다")
    fun joinByInviteCode() {
        // given
        val otherMember = memberRepository.save(
            Member(email = "other@test.com", nickname = "다른유저", provider = OAuthProvider.GOOGLE, providerId = "other-1", role = Role.USER)
        )
        val book = budgetBookFacade.create(otherMember.id!!, BudgetBookCreateRequest("다른 가계부"))

        // when & then
        performPost("/api/v1/budget-books/join", JoinByInviteCodeRequest(book.inviteCode, "나의닉네임"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(book.id))
    }
}
