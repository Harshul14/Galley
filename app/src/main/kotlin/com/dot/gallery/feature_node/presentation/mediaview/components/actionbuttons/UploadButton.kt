package com.dot.gallery.feature_node.presentation.mediaview.components.actionbuttons

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.dot.gallery.R
import com.dot.gallery.core.LocalMediaHandler
import com.dot.gallery.feature_node.domain.model.Media
import com.dot.gallery.feature_node.domain.upload.TelegramUploadManager
import com.dot.gallery.feature_node.presentation.mediaview.MediaViewViewModel
import com.dot.gallery.feature_node.presentation.util.rememberActivityResult
import kotlinx.coroutines.launch

@Composable
fun <T : Media> UploadButton(
    media: T,
    enabled: Boolean,
    followTheme: Boolean = false,
    viewModel: MediaViewViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val handler = LocalMediaHandler.current
    
    var isUploading by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    val isUploaded by viewModel.isUploaded(media.path).collectAsState(initial = null)
    
    val deleteResult = rememberActivityResult { }

    val title = if (isUploading) "Uploading..." 
                else if (isUploaded != null) "Uploaded" 
                else stringResource(R.string.nav_upload)
                
    val isButtonEnabled = enabled && !isUploading && isUploaded == null && !media.path.startsWith("telegram://")

    MediaViewButton(
        currentMedia = media,
        imageVector = if (isUploaded != null) Icons.Outlined.CloudDone else Icons.Outlined.CloudUpload,
        followTheme = followTheme,
        title = title,
        enabled = isButtonEnabled
    ) {
        scope.launch {
            isUploading = true
            val result = TelegramUploadManager.uploadMedia(context, media)
            isUploading = false
            if (result.isSuccess) {
                val image = result.getOrNull()
                if (image != null) {
                    viewModel.markAsUploaded(media.path, image.messageId.toLong(), image.fileId)
                }
                showDeleteDialog = true
            } else {
                Toast.makeText(context, result.exceptionOrNull()?.message ?: "Upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Upload Successful") },
            text = { Text("Do you want to delete this image from your device? It is safely backed up in Telegram.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    scope.launch {
                        handler.deleteMedia(deleteResult, listOf(media))
                    }
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Keep")
                }
            }
        )
    }
}
