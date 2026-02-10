package com.moasallim.api.application.auth

import com.moasallim.api.application.auth.request.TokenRefreshRequest
import com.moasallim.api.application.auth.response.MemberResponse
import com.moasallim.api.application.auth.response.TokenResponse
import com.moasallim.api.domain.member.MemberService
import com.moasallim.api.support.security.JwtProperties
import com.moasallim.api.support.security.JwtTokenProvider
import org.springframework.stereotype.Component

@Component
class AuthFacade(
    private val memberService: MemberService,
    private val jwtTokenProvider: JwtTokenProvider,
    private val jwtProperties: JwtProperties,
) {

    fun refreshToken(request: TokenRefreshRequest): TokenResponse {
        jwtTokenProvider.validateTokenOrThrow(request.refreshToken)

        val memberId = jwtTokenProvider.getMemberIdFromToken(request.refreshToken)
        val member = memberService.getById(memberId)
        val id = member.id!!

        val accessToken = jwtTokenProvider.createAccessToken(id)
        val refreshToken = jwtTokenProvider.createRefreshToken(id)

        return TokenResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresIn = jwtProperties.accessTokenExpiration / 1000,
        )
    }

    fun getMe(memberId: Long): MemberResponse {
        val member = memberService.getById(memberId)
        return MemberResponse.from(member)
    }
}
