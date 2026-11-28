package com.moasallim.api.support.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.web.reactive.function.client.WebClient

@Configuration
@EnableConfigurationProperties(SupabaseProperties::class)
class StorageConfig {

    @Bean("supabaseWebClient")
    @Profile("prod")
    fun supabaseWebClient(): WebClient {
        return WebClient.builder().build()
    }
}
