package com.dot.gallery.feature_node.data.data_source.upload

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uploaded_images")
data class UploadedImage(
    @PrimaryKey
    val localPath: String,
    val telegramMessageId: Long,
    val telegramFileId: String,
    val telegramFilePath: String? = null,
    val uploadedAt: Long
)
