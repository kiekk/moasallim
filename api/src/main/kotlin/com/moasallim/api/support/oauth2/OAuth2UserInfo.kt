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

object OAuth2UserInfoFactory {
    fun create(registrationId: String, attributes: Map<String, Any>): OAuth2UserInfo {
        return when (registrationId.lowercase()) {
            "google" -> GoogleOAuth2UserInfo(attributes)
            else -> throw IllegalArgumentException("Unsupported OAuth2 provider: $registrationId")
        }
    }
}
