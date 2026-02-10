package com.moasallim.api.support

import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import com.moasallim.api.domain.member.Role
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Primary

@TestConfiguration
class TestSecurityConfig {

    @Bean
    @Primary
    fun testMemberSetup(memberRepository: MemberRepository): TestMemberSetup {
        return TestMemberSetup(memberRepository)
    }
}

class TestMemberSetup(
    private val memberRepository: MemberRepository
) {
    fun createTestMember(): Member {
        return memberRepository.findByProviderAndProviderId(OAuthProvider.GOOGLE, "test-user-id")
            ?: memberRepository.save(
                Member(
                    email = "test@example.com",
                    nickname = "테스트유저",
                    profileImage = null,
                    provider = OAuthProvider.GOOGLE,
                    providerId = "test-user-id",
                    role = Role.USER
                )
            )
    }
}
