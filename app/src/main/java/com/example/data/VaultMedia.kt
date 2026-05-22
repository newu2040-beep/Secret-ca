package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_media")
data class VaultMedia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val filePath: String, // Path within internal storage
    val originalName: String,
    val mimeType: String,
    val addedTimestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val albumId: Int? = null,
    val sizeBytes: Long = 0L
)
