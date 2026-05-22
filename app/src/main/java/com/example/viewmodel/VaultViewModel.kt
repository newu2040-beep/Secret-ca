package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.VaultMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class VaultViewModel(
    application: Application,
    private val database: AppDatabase
) : AndroidViewModel(application) {

    val vaultMediaList: StateFlow<List<VaultMedia>> = database.vaultMediaDao().getAllMedia()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun importMedia(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val contentResolver = context.contentResolver
            
            var originalName = "unknown"
            var sizeBytes = 0L
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx != -1) originalName = cursor.getString(nameIdx)
                    if (sizeIdx != -1) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
            
            // Create a secure vault directory in internal storage
            val vaultDir = File(context.filesDir, "vault_items")
            if (!vaultDir.exists()) vaultDir.mkdirs()
            
            val newFile = File(vaultDir, "${System.currentTimeMillis()}_$originalName")
            
            try {
                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(newFile).use { output ->
                        input.copyTo(output)
                    }
                }
                
                val media = VaultMedia(
                    filePath = newFile.absolutePath,
                    originalName = originalName,
                    mimeType = mimeType,
                    sizeBytes = sizeBytes
                )
                
                database.vaultMediaDao().insertMedia(media)
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun deleteMedia(media: VaultMedia) {
        viewModelScope.launch(Dispatchers.IO) {
             val file = File(media.filePath)
             if (file.exists()) {
                 file.delete()
             }
             database.vaultMediaDao().deleteMediaById(media.id)
        }
    }

    fun getStorageMetrics(): StorageMetrics {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val totalBlocks = stat.blockCountLong
        val availableBlocks = stat.availableBlocksLong

        val totalSize = totalBlocks * blockSize
        val availableSize = availableBlocks * blockSize
        val usedSize = totalSize - availableSize

        return StorageMetrics(totalSize, usedSize, availableSize)
    }
}

data class StorageMetrics(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long
)
