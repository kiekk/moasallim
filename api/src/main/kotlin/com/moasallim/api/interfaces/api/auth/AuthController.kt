package com.moasallim.api.interfaces.api.auth

import com.moasallim.api.application.auth.AuthFacade
import com.moasallim.api.application.auth.request.TokenRefreshRequest
import com.moasallim.api.application.auth.response.MemberResponse
import com.moasallim.api.application.auth.response.TokenResponse
import com.moasallim.api.support.security.CurrentUser
import com.moasallim.api.support.security.UserPrincipal
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authFacade: AuthFacade,
) {

    @PostMapping("/refresh")
    fun refreshToken(@RequestBody request: TokenRefreshRequest): ResponseEntity<TokenResponse> {
        val response = authFacade.refreshToken(request)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/me")
    fun getMe(@CurrentUser user: UserPrincipal): ResponseEntity<MemberResponse> {
        val response = authFacade.getMe(user.id)
        return ResponseEntity.ok(response)
    }

    @PostMapping("/logout")
    fun logout(): ResponseEntity<Void> {
        return ResponseEntity.ok().build()
    }
}
