package com.moasallim.api.domain.asset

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

class AssetServiceTest @Autowired constructor(
    private val assetService: AssetService,
    private val assetBalanceRepository: AssetBalanceRepository,
    private val budgetBookRepository: BudgetBookRepository,
    private val memberRepository: MemberRepository,
) : IntegrationTest() {

    private var bookId: Long = 0L
    private var otherBookId: Long = 0L

    @BeforeEach
    fun setUp() {
        val member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
        bookId = budgetBookRepository.save(BudgetBook.create("테스트 가계부", null, member.id!!)).id!!
        otherBookId = budgetBookRepository.save(BudgetBook.create("다른 가계부", null, member.id!!)).id!!
    }

    @Test
    @DisplayName("계좌를 만들면 활성 계좌 목록에 나온다")
    fun createAccount() {
        val account = assetService.createAccount(bookId, "생활비 통장", AssetType.DEPOSIT, null)
        val accounts = assetService.getActiveAccounts(bookId)
        assertThat(accounts).extracting("id").containsExactly(account.id)
        assertThat(accounts[0].ownerMemberId).isNull()
        assertThat(accounts[0].isActive).isTrue()
    }

    @Test
    @DisplayName("같은 달 잔액을 다시 넣으면 덮어쓴다")
    fun setBalanceOverwrites() {
        val id = assetService.createAccount(bookId, "생활비 통장", AssetType.DEPOSIT, null).id!!
        val first = assetService.setBalance(bookId, id, 2026, 11, 3_000_000)
        val second = assetService.setBalance(bookId, id, 2026, 11, 3_200_000)
        assertThat(second.id).isEqualTo(first.id)
        assertThat(second.amount).isEqualTo(3_200_000)
    }

    @Test
    @DisplayName("비활성화한 계좌는 목록에서 빠지고 잔액 기록은 남는다")
    fun deactivateKeepsBalances() {
        val id = assetService.createAccount(bookId, "청약", AssetType.SAVINGS, null).id!!
        assetService.setBalance(bookId, id, 2026, 9, 12_000_000)
        assetService.deactivateAccount(bookId, id)
        assertThat(assetService.getActiveAccounts(bookId)).isEmpty()
        assertThat(assetBalanceRepository.findAllByAssetAccountIdIn(listOf(id))).hasSize(1)
    }

    @Test
    @DisplayName("다른 가계부의 계좌 id로는 찾을 수 없다")
    fun otherBookAccountNotFound() {
        val id = assetService.createAccount(otherBookId, "남의 통장", AssetType.DEPOSIT, null).id!!
        assertThatThrownBy { assetService.setBalance(bookId, id, 2026, 11, 1) }
            .isInstanceOf(CoreException::class.java).extracting("errorType").isEqualTo(ErrorType.ASSET_ACCOUNT_NOT_FOUND)
        assertThatThrownBy { assetService.updateAccount(bookId, id, "x", AssetType.DEPOSIT, null, 0) }
            .isInstanceOf(CoreException::class.java).extracting("errorType").isEqualTo(ErrorType.ASSET_ACCOUNT_NOT_FOUND)
    }

    @Test
    @DisplayName("잘못된 입력은 BAD_REQUEST")
    fun invalidInput() {
        val id = assetService.createAccount(bookId, "통장", AssetType.DEPOSIT, null).id!!
        listOf(
            { assetService.setBalance(bookId, id, 2026, 11, -1) },
            { assetService.setBalance(bookId, id, 2026, 0, 100) },
            { assetService.setBalance(bookId, id, 2026, 13, 100) },
            { assetService.createAccount(bookId, "  ", AssetType.DEPOSIT, null) },
            { assetService.createAccount(bookId, "가".repeat(51), AssetType.DEPOSIT, null) },
        ).forEach { call ->
            assertThatThrownBy { call() }.isInstanceOf(CoreException::class.java)
                .extracting("errorType").isEqualTo(ErrorType.BAD_REQUEST)
        }
    }
}
