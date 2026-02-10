package com.moasallim.api.infrastructure.member

import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.OAuthProvider
import org.springframework.data.jpa.repository.JpaRepository

interface MemberJpaRepository : JpaRepository<Member, Long> {
    fun findByProviderAndProviderId(provider: OAuthProvider, providerId: String): Member?
}
