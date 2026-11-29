package com.moasallim.api.support.oauth2

interface OAuth2UserInfo {
    val id: String
    val email: String
    val nickname: String
    val profileImage: String?
}

class GoogleOAuth2UserInfo(
    private val attributes: Map<String, Any>
) : OAuth2UserInfo {

    override val id: String
        get() = attributes["sub"] as String

    override val email: String
        get() = attributes["email"] as String

    override val nickname: String
        get() = attributes["name"] as String

    override val profileImage: String?
        get() = attributes["picture"] as? String
}

class KakaoOAuth2UserInfo(
    private val attributes: Map<String, Any>
) : OAuth2UserInfo {

    private val kakaoAccount: Map<*, *>
        get() = attributes["kakao_account"] as? Map<*, *> ?: emptyMap<String, Any>()

    private val profile: Map<*, *>
        get() = kakaoAccount["profile"] as? Map<*, *> ?: emptyMap<String, Any>()

    override val id: String
        get() = attributes["id"].toString()

    override val email: String
        get() = kakaoAccount["email"] as? String ?: ""

    override val nickname: String
        get() = profile["nickname"] as? String ?: ""

    override val profileImage: String?
        get() = profile["profile_image_url"] as? String
}

class NaverOAuth2UserInfo(
    private val attributes: Map<String, Any>
) : OAuth2UserInfo {

    private val response: Map<*, *>
        get() = attributes["response"] as? Map<*, *> ?: emptyMap<String, Any>()

    override val id: String
        get() = response["id"] as? String ?: ""

    override val email: String
        get() = response["email"] as? String ?: ""

    override val nickname: String
        get() = response["nickname"] as? String ?: ""

    override val profileImage: String?
        get() = response["profile_image"] as? String
}

object OAuth2UserInfoFactory {
    fun create(registrationId: String, attributes: Map<String, Any>): OAuth2UserInfo {
        return when (registrationId.lowercase()) {
            "google" -> GoogleOAuth2UserInfo(attributes)
            "kakao" -> KakaoOAuth2UserInfo(attributes)
            "naver" -> NaverOAuth2UserInfo(attributes)
            else -> throw IllegalArgumentException("Unsupported OAuth2 provider: $registrationId")
        }
    }
}
