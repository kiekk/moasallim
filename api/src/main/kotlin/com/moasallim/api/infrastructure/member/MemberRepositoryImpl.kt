package com.moasallim.api.infrastructure.member

import com.moasallim.api.domain.member.Member
import com.moasallim.api.domain.member.MemberRepository
import com.moasallim.api.domain.member.OAuthProvider
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Repository

@Repository
class MemberRepositoryImpl(
    private val memberJpaRepository: MemberJpaRepository,
) : MemberRepository {

    override fun findById(id: Long): Member? {
        return memberJpaRepository.findByIdOrNull(id)
    }

    override fun findByProviderAndProviderId(provider: OAuthProvider, providerId: String): Member? {
        return memberJpaRepository.findByProviderAndProviderId(provider, providerId)
    }

    override fun save(member: Member): Member {
        return memberJpaRepository.save(member)
    }
}
