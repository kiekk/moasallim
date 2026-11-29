package com.moasallim.api.interfaces.api.auth

import com.moasallim.api.application.auth.request.TokenRefreshRequest
import com.moasallim.api.support.E2ETest
import com.moasallim.api.support.security.JwtTokenProvider
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class AuthControllerTest @Autowired constructor(
    private val jwtTokenProvider: JwtTokenProvider,
) : E2ETest() {

    @Test
    @DisplayName("현재 사용자 정보를 조회할 수 있다")
    fun getMe() {
        performGet("/api/v1/auth/me")
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.id").value(testMemberId))
            .andExpect(jsonPath("$.data.email").value("test@example.com"))
            .andExpect(jsonPath("$.data.nickname").value("테스트유저"))
            .andExpect(jsonPath("$.data.provider").value("GOOGLE"))
    }

    @Test
    @DisplayName("리프레시 토큰으로 새 토큰을 발급할 수 있다")
    fun refreshToken() {
        // given
        val refreshToken = jwtTokenProvider.createRefreshToken(testMemberId)

        // when & then
        performPost("/api/v1/auth/refresh", TokenRefreshRequest(refreshToken))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty)
            .andExpect(jsonPath("$.data.refreshToken").isNotEmpty)
            .andExpect(jsonPath("$.data.expiresIn").isNumber)
    }

    @Test
    @DisplayName("로그아웃 할 수 있다")
    fun logout() {
        performPost("/api/v1/auth/logout", mapOf<String, String>())
            .andExpect(status().isOk)
    }

    @Test
    @DisplayName("토큰 없이 API를 호출하면 401")
    fun withoutToken() {
        mockMvc.perform(get("/api/v1/auth/me"))
            .andExpect(status().isUnauthorized)
            .andExpect(jsonPath("$.meta.errorCode").value("UNAUTHORIZED"))
        mockMvc.perform(get("/api/v1/budget-books"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    @DisplayName("유효하지 않은 토큰으로 호출하면 401")
    fun withInvalidToken() {
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer invalid.token.value"))
            .andExpect(status().isUnauthorized)
        mockMvc.perform(get("/api/v1/budget-books").header("Authorization", "Bearer invalid.token.value"))
            .andExpect(status().isUnauthorized)
    }
}
