package com.moasallim.api.infrastructure.storage

import com.moasallim.api.domain.storage.FileStorageService
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Paths

@Service
@Profile("!prod")
class LocalFileStorageService : FileStorageService {

    private val baseDir: String = System.getProperty("java.io.tmpdir") + "/moasallim-uploads"

    override fun upload(bucket: String, path: String, data: ByteArray, contentType: String): String {
        val filePath = Paths.get(baseDir, bucket, path)
        Files.createDirectories(filePath.parent)
        Files.write(filePath, data)
        return getPublicUrl(bucket, path)
    }

    override fun delete(bucket: String, path: String) {
        val filePath = Paths.get(baseDir, bucket, path)
        Files.deleteIfExists(filePath)
    }

    override fun getPublicUrl(bucket: String, path: String): String {
        return "/uploads/$bucket/$path"
    }
}
