package com.moasallim.api.domain.asset

import com.moasallim.api.domain.budgetbook.BudgetBook
import com.moasallim.api.domain.budgetbook.BudgetBookRepository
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

class AssetNetWorthTest @Autowired constructor(
    private val assetService: AssetService,
    private val budgetBookRepository: BudgetBookRepository,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private var bookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        bookId = budgetBookRepository.save(BudgetBook.create("테스트 가계부", null, member.id!!)).id!!
    }

    private fun account(name: String, type: AssetType): Long =
        assetService.createAccount(bookId, name, type, null).id!!

    @Test
    @DisplayName("순자산 = 자산 합 - 대출 합")
    fun netWorth() {
        val deposit = account("생활비", AssetType.DEPOSIT)
        val loan = account("전세대출", AssetType.LOAN)
        assetService.setBalance(bookId, deposit, 2026, 11, 173_400_000)
        assetService.setBalance(bookId, loan, 2026, 11, 50_000_000)
        val nw = assetService.getNetWorth(bookId, 2026, 11)
        assertThat(nw.totalAssets).isEqualTo(173_400_000)
        assertThat(nw.totalLiabilities).isEqualTo(50_000_000)
        assertThat(nw.netWorth).isEqualTo(123_400_000)
    }

    @Test
    @DisplayName("그 달 잔액이 없으면 이전 가장 최근 값을 쓰고, 이후 달 값은 쓰지 않는다")
    fun carryForward() {
        val id = account("청약", AssetType.SAVINGS)
        assetService.setBalance(bookId, id, 2026, 7, 10_000_000)
        assetService.setBalance(bookId, id, 2026, 9, 12_000_000)
        assetService.setBalance(bookId, id, 2026, 12, 99_000_000)
        val row = assetService.getNetWorth(bookId, 2026, 11).accounts.single()
        assertThat(row.amount).isEqualTo(12_000_000)
        assertThat(row.balanceYear).isEqualTo(2026)
        assertThat(row.balanceMonth).isEqualTo(9)
    }

    @Test
    @DisplayName("이전 잔액이 하나도 없는 계좌는 0이고 연·월이 null")
    fun noBalanceYet() {
        account("새 통장", AssetType.DEPOSIT)
        val row = assetService.getNetWorth(bookId, 2026, 11).accounts.single()
        assertThat(row.amount).isZero()
        assertThat(row.balanceYear).isNull()
        assertThat(row.balanceMonth).isNull()
    }

    @Test
    @DisplayName("비활성 계좌는 과거 달을 포함해 모든 달에서 빠진다")
    fun inactiveExcludedEverywhere() {
        val id = account("해지한 적금", AssetType.SAVINGS)
        assetService.setBalance(bookId, id, 2026, 5, 5_000_000)
        assetService.deactivateAccount(bookId, id)
        assertThat(assetService.getNetWorth(bookId, 2026, 5).netWorth).isZero()
        assertThat(assetService.getNetWorthTrend(bookId, 2026, 11)).allMatch { it.netWorth == 0L }
    }

    @Test
    @DisplayName("추이는 12건이고 연도를 넘어 오래된 달부터 나온다")
    fun trendAcrossYears() {
        val id = account("생활비", AssetType.DEPOSIT)
        assetService.setBalance(bookId, id, 2025, 12, 1_000_000)
        assetService.setBalance(bookId, id, 2026, 2, 3_000_000)
        val trend = assetService.getNetWorthTrend(bookId, 2026, 3)
        assertThat(trend).hasSize(12)
        assertThat(trend.first().year to trend.first().month).isEqualTo(2025 to 4)
        assertThat(trend.last().year to trend.last().month).isEqualTo(2026 to 3)
        assertThat(trend.map { it.netWorth }.takeLast(4)).containsExactly(1_000_000L, 1_000_000L, 3_000_000L, 3_000_000L)
        assertThat(trend.first().netWorth).isZero()
    }

    @Test
    @DisplayName("계좌가 없는 가계부는 전부 0이고 추이는 12건")
    fun emptyBook() {
        val nw = assetService.getNetWorth(bookId, 2026, 1)
        assertThat(nw.netWorth).isZero()
        assertThat(nw.accounts).isEmpty()
        assertThat(assetService.getNetWorthTrend(bookId, 2026, 1)).hasSize(12)
    }
}
