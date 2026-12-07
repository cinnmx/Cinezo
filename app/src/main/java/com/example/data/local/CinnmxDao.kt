package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CinnmxDao {

    // Watchlist
    @Query("SELECT * FROM watchlist ORDER BY addedAt DESC")
    fun observeWatchlist(): Flow<List<WatchlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM watchlist WHERE mediaKey = :mediaKey)")
    fun observeIsInWatchlist(mediaKey: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchlist(item: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE mediaKey = :mediaKey")
    suspend fun deleteWatchlist(mediaKey: String)

    // Continue Watching
    @Query("SELECT * FROM continue_watching ORDER BY updatedAt DESC LIMIT 20")
    fun observeContinueWatching(): Flow<List<ContinueWatchingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContinueWatching(item: ContinueWatchingEntity)

    @Query("DELETE FROM continue_watching WHERE mediaKey = :mediaKey")
    suspend fun deleteContinueWatching(mediaKey: String)

    // Downloads
    @Query("SELECT * FROM downloads ORDER BY createdAt DESC")
    fun observeAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE status = 'COMPLETED' ORDER BY createdAt DESC")
    fun observeCompletedDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE downloadId = :downloadId LIMIT 1")
    fun observeDownloadById(downloadId: String): Flow<DownloadEntity?>

    @Query("SELECT * FROM downloads WHERE downloadId = :downloadId LIMIT 1")
    suspend fun getDownloadById(downloadId: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE mediaKey = :mediaKey")
    fun observeDownloadsForMedia(mediaKey: String): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(download: DownloadEntity)

    @Query(
        "UPDATE downloads SET status = :status, progressPercent = :progress, bytesDownloaded = :bytes, totalBytes = :total, localFilePath = :localPath, isHls = :isHls, errorMessage = :error WHERE downloadId = :downloadId"
    )
    suspend fun updateDownloadProgress(
        downloadId: String,
        status: String,
        progress: Int,
        bytes: Long,
        total: Long,
        localPath: String?,
        isHls: Boolean,
        error: String?
    )

    @Query("DELETE FROM downloads WHERE downloadId = :downloadId")
    suspend fun deleteDownload(downloadId: String)

    @Query("DELETE FROM downloads")
    suspend fun clearAllDownloads()

    // Search history
    @Query("SELECT * FROM search_history ORDER BY updatedAt DESC LIMIT 10")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchHistory(entry: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchHistory(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}
