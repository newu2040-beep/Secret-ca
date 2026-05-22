package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VaultMediaDao {
    @Query("SELECT * FROM vault_media ORDER BY addedTimestamp DESC")
    fun getAllMedia(): Flow<List<VaultMedia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: VaultMedia): Long

    @Update
    suspend fun updateMedia(media: VaultMedia)

    @Query("DELETE FROM vault_media WHERE id = :id")
    suspend fun deleteMediaById(id: Int)
}
