package com.moasallim.api.interfaces.api.asset

import com.moasallim.api.application.asset.request.AssetAccountCreateRequest
import com.moasallim.api.application.asset.request.AssetBalanceRequest
import com.moasallim.api.application.budgetbook.BudgetBookFacade
import com.moasallim.api.application.budgetbook.request.BudgetBookCreateRequest
import com.moasallim.api.domain.asset.AssetService
import com.moasallim.api.domain.asset.AssetType
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.E2ETest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.ResultActions
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class AssetControllerTest @Autowired constructor(
    private val budgetBookFacade: BudgetBookFacade,
    private val memberRepository: MemberRepository,
    private val assetService: AssetService,
) : E2ETest() {

    private var bookId: Long = 0L
    private lateinit var base: String

    @BeforeEach
    fun setUp() {
        val book = budgetBookFacade.create(testMemberId, BudgetBookCreateRequest("테스트 가계부"))
        bookId = book.id
        base = "/api/v1/budget-books/$bookId/assets"
    }

    private fun createAccount(name: String, type: AssetType, ownerMemberId: Long? = null, url: String = base): ResultActions =
        performPost(url, AssetAccountCreateRequest(name, type, ownerMemberId))

    private fun createAccountId(name: String, type: AssetType): Long {
        val json = createAccount(name, type).andReturn().response.contentAsString
        return objectMapper.readTree(json)["data"]["id"].asLong()
    }

    private fun otherBook(): Pair<Long, Long> {
        val other = memberRepository.save(
            Member(email = "other@test.com", nickname = "다른유저", provider = OAuthProvider.GOOGLE, providerId = "other-1", role = Role.USER)
        )
        val otherBookId = budgetBookFacade.create(other.id!!, BudgetBookCreateRequest("남의 가계부")).id
        val otherBookMemberId = budgetBookFacade.getMembers(otherBookId, other.id!!)[0].id
        return otherBookId to otherBookMemberId
    }

    @Test
    @DisplayName("계좌 생성 후 목록 조회")
    fun createAndList() {
        createAccount("생활비 통장", AssetType.DEPOSIT)
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.name").value("생활비 통장"))

        performGet(base)
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(1))
            .andExpect(jsonPath("$.data[0].name").value("생활비 통장"))
            .andExpect(jsonPath("$.data[0].type").value("DEPOSIT"))
    }

    @Test
    @DisplayName("잔액 입력 후 요약에 반영")
    fun summary() {
        val deposit = createAccountId("생활비 통장", AssetType.DEPOSIT)
        val loan = createAccountId("전세대출", AssetType.LOAN)
        performPut("$base/$deposit/balances/2026/10", AssetBalanceRequest(3_000_000)).andExpect(status().isOk)
        performPut("$base/$deposit/balances/2026/11", AssetBalanceRequest(3_200_000))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.assetId").value(deposit))
            .andExpect(jsonPath("$.data.amount").value(3_200_000))
        performPut("$base/$loan/balances/2026/11", AssetBalanceRequest(1_000_000)).andExpect(status().isOk)

        performGet("$base/summary?year=2026&month=11")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.netWorth").value(2_200_000))
            .andExpect(jsonPath("$.data.totalAssets").value(3_200_000))
            .andExpect(jsonPath("$.data.totalLiabilities").value(1_000_000))
            .andExpect(jsonPath("$.data.previousNetWorth").value(3_000_000))
            .andExpect(jsonPath("$.data.change").value(-800_000))
            .andExpect(jsonPath("$.data.accounts.length()").value(2))
    }

    @Test
    @DisplayName("전월 이전 잔액이 없으면 전월 대비 증감은 null")
    fun summaryFirstMonth() {
        val deposit = createAccountId("생활비 통장", AssetType.DEPOSIT)
        performPut("$base/$deposit/balances/2026/11", AssetBalanceRequest(3_200_000)).andExpect(status().isOk)

        performGet("$base/summary?year=2026&month=11")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.netWorth").value(3_200_000))
            .andExpect(jsonPath("$.data.previousNetWorth").value(org.hamcrest.Matchers.nullValue()))
            .andExpect(jsonPath("$.data.change").value(org.hamcrest.Matchers.nullValue()))
    }

    @Test
    @DisplayName("요약과 추이의 연·월이 범위를 벗어나면 400")
    fun invalidMonthQuery() {
        performGet("$base/summary?year=2026&month=13").andExpect(status().isBadRequest)
        performGet("$base/trend?year=2026&month=0").andExpect(status().isBadRequest)
        performGet("$base/summary?year=0&month=1").andExpect(status().isBadRequest)
        performGet("$base/trend?year=0&month=1").andExpect(status().isBadRequest)
    }

    @Test
    @DisplayName("추이는 12건")
    fun trend() {
        createAccountId("생활비 통장", AssetType.DEPOSIT)

        performGet("$base/trend?year=2026&month=11")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.length()").value(12))
            .andExpect(jsonPath("$.data[11].month").value(11))
    }

    @Test
    @DisplayName("계좌 수정")
    fun update() {
        val id = createAccountId("생활비 통장", AssetType.DEPOSIT)

        performPatch("$base/$id", mapOf("name" to "비상금", "type" to "SAVINGS", "sortOrder" to 2))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.name").value("비상금"))
            .andExpect(jsonPath("$.data.type").value("SAVINGS"))
            .andExpect(jsonPath("$.data.sortOrder").value(2))

        // 순서를 보내지 않으면 기존 순서를 유지한다
        performPatch("$base/$id", mapOf("name" to "비상금2", "type" to "SAVINGS"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.name").value("비상금2"))
            .andExpect(jsonPath("$.data.sortOrder").value(2))
    }

    @Test
    @DisplayName("계좌 삭제 후 목록과 요약에서 빠짐")
    fun delete() {
        val id = createAccountId("생활비 통장", AssetType.DEPOSIT)
        performPut("$base/$id/balances/2026/11", AssetBalanceRequest(3_200_000))

        performDelete("$base/$id").andExpect(status().isNoContent)

        performGet(base).andExpect(jsonPath("$.data.length()").value(0))
        performGet("$base/summary?year=2026&month=11").andExpect(jsonPath("$.data.netWorth").value(0))
    }

    @Test
    @DisplayName("멤버가 아니면 403")
    fun notMember() {
        val (otherBookId, _) = otherBook()

        performGet("/api/v1/budget-books/$otherBookId/assets")
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.meta.errorCode").value("BUDGET_BOOK_ACCESS_DENIED"))
    }

    @Test
    @DisplayName("다른 가계부의 계좌 id 는 404")
    fun otherBooksAccount() {
        val (otherBookId, _) = otherBook()
        val foreignId = assetService.createAccount(otherBookId, "남의 계좌", AssetType.DEPOSIT, null).id!!

        performPut("$base/$foreignId/balances/2026/11", AssetBalanceRequest(1000))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.meta.errorCode").value("ASSET_ACCOUNT_NOT_FOUND"))
    }

    @Test
    @DisplayName("음수 잔액과 13월은 400")
    fun invalidBalance() {
        val id = createAccountId("생활비 통장", AssetType.DEPOSIT)

        performPut("$base/$id/balances/2026/11", AssetBalanceRequest(-1)).andExpect(status().isBadRequest)
        performPut("$base/$id/balances/2026/13", AssetBalanceRequest(1)).andExpect(status().isBadRequest)
    }

    @Test
    @DisplayName("이 가계부 멤버가 아닌 명의자는 404")
    fun ownerNotInBook() {
        val (_, otherBookMemberId) = otherBook()

        createAccount("남의 명의", AssetType.DEPOSIT, otherBookMemberId)
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.meta.errorCode").value("BUDGET_BOOK_MEMBER_NOT_FOUND"))
    }

    @Test
    @DisplayName("명의자를 지정하면 닉네임이 응답에 포함된다")
    fun ownerNickname() {
        val myBookMemberId = budgetBookFacade.getMembers(bookId, testMemberId)[0].id

        createAccount("내 통장", AssetType.DEPOSIT, myBookMemberId)
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.data.ownerMemberId").value(myBookMemberId))
            .andExpect(jsonPath("$.data.ownerNickname").isNotEmpty)
    }
}
