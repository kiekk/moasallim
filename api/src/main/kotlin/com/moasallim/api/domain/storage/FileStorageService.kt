package com.moasallim.api.domain.storage

interface FileStorageService {

    fun upload(bucket: String, path: String, data: ByteArray, contentType: String): String

    fun delete(bucket: String, path: String)

    fun getPublicUrl(bucket: String, path: String): String
}
