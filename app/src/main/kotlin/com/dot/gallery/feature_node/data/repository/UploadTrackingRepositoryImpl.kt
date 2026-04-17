package com.dot.gallery.feature_node.data.repository

import com.dot.gallery.core.telegram.api.TelegramApiClient
import com.dot.gallery.core.telegram.api.TelegramService
import com.dot.gallery.core.telegram.data.model.TelegramImage
import com.dot.gallery.feature_node.data.data_source.InternalDatabase
import com.dot.gallery.feature_node.data.data_source.upload.UploadedImage
import com.dot.gallery.feature_node.domain.repository.UploadTrackingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume

class UploadTrackingRepositoryImpl @Inject constructor(
    private val database: InternalDatabase
) : UploadTrackingRepository {

    private val dao = database.getUploadedImageDao()
    private val apiClient = TelegramApiClient() // Can also be injected

    override fun getUploadedImagesFlow(): Flow<List<UploadedImage>> = dao.getUploadedImagesFlow()

    override fun getUploadedImageFlow(localPath: String): Flow<UploadedImage?> = dao.getUploadedImageFlow(localPath)

    override suspend fun getUploadedImage(localPath: String): UploadedImage? = dao.getUploadedImage(localPath)

    override suspend fun markAsUploaded(
        localPath: String,
        telegramMessageId: Long,
        telegramFileId: String,
        telegramFilePath: String?
    ) {
        val image = UploadedImage(
            localPath = localPath,
            telegramMessageId = telegramMessageId,
            telegramFileId = telegramFileId,
            telegramFilePath = telegramFilePath,
            uploadedAt = System.currentTimeMillis()
        )
        dao.insertUploadedImage(image)
    }

    override suspend fun removeLocalTracking(localPath: String) {
        dao.getUploadedImage(localPath)?.let {
            dao.deleteUploadedImage(it)
        }
    }

    override suspend fun syncTelegramMedia() = withContext(Dispatchers.IO) {
        try {
            val images = suspendCancellableCoroutine<List<TelegramImage>> { continuation ->
                apiClient.retrieveImages(object : TelegramService.RetrieveImagesCallback {
                    override fun onSuccess(images: List<TelegramImage>) {
                        continuation.resume(images)
                    }

                    override fun onError(errorMessage: String) {
                        continuation.resume(emptyList()) // or throw error depending on design
                    }
                })
            }

            val existing = dao.getUploadedImagesFlow().firstOrNull() ?: emptyList()
            val existingMessageIds = existing.map { it.telegramMessageId }.toSet()

            images.forEach { image ->
                if (!existingMessageIds.contains(image.messageId.toLong())) {
                    // Resolve file path immediately to cache HTTP links
                    val filePath = suspendCancellableCoroutine<String?> { pathCont ->
                        apiClient.getFileInfo(image.fileId, object : TelegramService.DownloadCallback {
                            override fun onSuccess(imageData: ByteArray?, filePath: String) {
                                pathCont.resume(filePath)
                            }

                            override fun onError(errorMessage: String) {
                                pathCont.resume(null)
                            }
                        })
                    }

                    if (filePath != null) {
                        markAsUploaded(
                            localPath = "telegram://${image.fileId}",
                            telegramMessageId = image.messageId.toLong(),
                            telegramFileId = image.fileId,
                            telegramFilePath = filePath 
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
