package com.moasallim.api.support.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "supabase.storage")
data class SupabaseProperties(
    val enabled: Boolean = false,
    val url: String = "",
    val serviceKey: String = "",
    val bucket: String = "maintenance-receipts",
)
