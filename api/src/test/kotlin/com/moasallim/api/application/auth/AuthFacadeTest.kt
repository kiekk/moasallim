package com.moasallim.api.application.auth

import com.moasallim.api.application.auth.request.TokenRefreshRequest
import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import com.moasallim.api.support.IntegrationTest
import com.moasallim.api.support.error.CoreException
import com.moasallim.api.support.security.JwtTokenProvider
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

class AuthFacadeTest @Autowired constructor(
    private val authFacade: AuthFacade,
    private val memberRepository: MemberRepository,
    private val jwtTokenProvider: JwtTokenProvider,
) : IntegrationTest() {

    private lateinit var member: Member

    @BeforeEach
    fun setUp() {
        member = memberRepository.save(
            Member(email = "test@test.com", nickname = "테스트", provider = OAuthProvider.GOOGLE, providerId = "g-1", role = Role.USER)
        )
    }

    @Test
    @DisplayName("리프레시 토큰으로 새 토큰을 발급할 수 있다")
    fun refreshToken() {
        // given
        val refreshToken = jwtTokenProvider.createRefreshToken(member.id!!)

        // when
        val response = authFacade.refreshToken(TokenRefreshRequest(refreshToken))

        // then
        assertThat(response.accessToken).isNotBlank()
        assertThat(response.refreshToken).isNotBlank()
        assertThat(response.expiresIn).isGreaterThan(0)
    }

    @Test
    @DisplayName("유효하지 않은 리프레시 토큰으로 갱신 시 예외가 발생한다")
    fun refreshTokenWithInvalidToken() {
        // when & then
        assertThatThrownBy { authFacade.refreshToken(TokenRefreshRequest("invalid-token")) }
            .isInstanceOf(CoreException::class.java)
    }

    @Test
    @DisplayName("현재 사용자 정보를 조회할 수 있다")
    fun getMe() {
        // when
        val response = authFacade.getMe(member.id!!)

        // then
        assertThat(response.id).isEqualTo(member.id)
        assertThat(response.email).isEqualTo("test@test.com")
        assertThat(response.nickname).isEqualTo("테스트")
        assertThat(response.provider).isEqualTo("GOOGLE")
    }
}
