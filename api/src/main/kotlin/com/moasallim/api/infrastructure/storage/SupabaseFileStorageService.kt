package com.moasallim.api.infrastructure.storage

import com.moasallim.api.domain.storage.FileStorageService
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
@Profile("prod")
class SupabaseFileStorageService(
    @Qualifier("supabaseWebClient") private val webClient: WebClient,
    @Value("\${supabase.storage.url}") private val supabaseUrl: String,
    @Value("\${supabase.storage.service-key}") private val serviceKey: String,
) : FileStorageService {

    override fun upload(bucket: String, path: String, data: ByteArray, contentType: String): String {
        webClient.post()
            .uri("$supabaseUrl/storage/v1/object/$bucket/$path")
            .header("Authorization", "Bearer $serviceKey")
            .header("Content-Type", contentType)
            .bodyValue(data)
            .retrieve()
            .toBodilessEntity()
            .block()

        return getPublicUrl(bucket, path)
    }

    override fun delete(bucket: String, path: String) {
        webClient.delete()
            .uri("$supabaseUrl/storage/v1/object/$bucket/$path")
            .header("Authorization", "Bearer $serviceKey")
            .retrieve()
            .toBodilessEntity()
            .block()
    }

    override fun getPublicUrl(bucket: String, path: String): String {
        return "$supabaseUrl/storage/v1/object/public/$bucket/$path"
    }
}
