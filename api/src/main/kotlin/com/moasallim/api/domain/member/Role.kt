package com.moasallim.api.domain.member

enum class Role {
    USER,
    ADMIN;

    fun toAuthority(): String = "ROLE_$name"
}
