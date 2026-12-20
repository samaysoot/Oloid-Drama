package com.shortdrama.app.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watch_progress")
data class WatchProgress(
    @PrimaryKey val episodeId: String,
    val dramaId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long,
)

@Dao
interface WatchProgressDao {

    @Query("SELECT * FROM watch_progress")
    fun observeAll(): Flow<List<WatchProgress>>

    @Query("SELECT * FROM watch_progress WHERE episodeId = :episodeId LIMIT 1")
    suspend fun findByEpisode(episodeId: String): WatchProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: WatchProgress)

    @Query("DELETE FROM watch_progress WHERE episodeId = :episodeId")
    suspend fun deleteByEpisode(episodeId: String)

    @Query("DELETE FROM watch_progress")
    suspend fun clear()
}
