package com.dot.gallery.feature_node.domain.upload

import android.content.Context
import com.dot.gallery.core.telegram.api.TelegramApiClient
import com.dot.gallery.core.telegram.api.TelegramService
import com.dot.gallery.core.telegram.data.model.TelegramImage
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.util.getUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

object TelegramUploadManager {
    private val apiClient = TelegramApiClient()

    suspend fun uploadMedia(context: Context, media: Media): Result<TelegramImage> = withContext(Dispatchers.IO) {
        try {
            val uri = media.getUri()
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(Exception("Could not read media file"))

            suspendCancellableCoroutine { continuation ->
                apiClient.uploadImage(bytes, object : TelegramService.UploadCallback {
                    override fun onSuccess(image: TelegramImage) {
                        continuation.resume(Result.success(image))
                    }

                    override fun onError(errorMessage: String) {
                        continuation.resume(Result.failure(Exception(errorMessage)))
                    }
                })
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
