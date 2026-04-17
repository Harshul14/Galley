package com.dot.gallery.feature_node.data.data_source.upload

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadedImageDao {

    @Query("SELECT * FROM uploaded_images")
    fun getUploadedImagesFlow(): Flow<List<UploadedImage>>

    @Query("SELECT * FROM uploaded_images WHERE localPath = :localPath LIMIT 1")
    suspend fun getUploadedImage(localPath: String): UploadedImage?

    @Query("SELECT * FROM uploaded_images WHERE localPath = :localPath LIMIT 1")
    fun getUploadedImageFlow(localPath: String): Flow<UploadedImage?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUploadedImage(image: UploadedImage)

    @Delete
    suspend fun deleteUploadedImage(image: UploadedImage)

    @Query("DELETE FROM uploaded_images")
    suspend fun deleteAll()
}
