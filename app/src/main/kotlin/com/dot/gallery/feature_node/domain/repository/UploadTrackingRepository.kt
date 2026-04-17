package com.dot.gallery.feature_node.domain.repository

import com.dot.gallery.feature_node.data.data_source.upload.UploadedImage
import kotlinx.coroutines.flow.Flow

interface UploadTrackingRepository {
    fun getUploadedImagesFlow(): Flow<List<UploadedImage>>
    fun getUploadedImageFlow(localPath: String): Flow<UploadedImage?>
    suspend fun getUploadedImage(localPath: String): UploadedImage?
    
    suspend fun markAsUploaded(localPath: String, telegramMessageId: Long, telegramFileId: String, telegramFilePath: String? = null)
    suspend fun removeLocalTracking(localPath: String)
    
    suspend fun syncTelegramMedia()
}
