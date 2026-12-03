package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.example.data.model.Track
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val language: String,
    val artworkUrl: String,
    val streamUrl: String,
    val durationMs: Long,
    val localAudioPath: String? = null,
    val localArtworkPath: String? = null,
    val fileSizeBytes: Long = 0L,
    val isDownloaded: Boolean = false,
    val isFavorite: Boolean = false,
    val isLocalImport: Boolean = false,
    val downloadedAt: Long = 0L
)

fun TrackEntity.toDomain(): Track = Track(
    id = id,
    title = title,
    artist = artist,
    album = album,
    genre = genre,
    language = language,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationMs = durationMs,
    localAudioPath = localAudioPath,
    localArtworkPath = localArtworkPath,
    fileSizeBytes = fileSizeBytes,
    isDownloaded = isDownloaded,
    isFavorite = isFavorite,
    isLocalImport = isLocalImport,
    downloadedAt = downloadedAt
)

fun Track.toEntity(): TrackEntity = TrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    genre = genre,
    language = language,
    artworkUrl = artworkUrl,
    streamUrl = streamUrl,
    durationMs = durationMs,
    localAudioPath = localAudioPath,
    localArtworkPath = localArtworkPath,
    fileSizeBytes = fileSizeBytes,
    isDownloaded = isDownloaded,
    isFavorite = isFavorite,
    isLocalImport = isLocalImport,
    downloadedAt = downloadedAt
)

@Dao
interface TrackDao {
    @Query("SELECT * FROM saved_tracks WHERE isDownloaded = 1 ORDER BY downloadedAt DESC")
    fun observeDownloadedTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM saved_tracks WHERE isFavorite = 1 ORDER BY downloadedAt DESC")
    fun observeFavoriteTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM saved_tracks")
    fun observeAllSavedTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM saved_tracks WHERE id = :id LIMIT 1")
    suspend fun getTrackById(id: String): TrackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: TrackEntity)

    @Query("DELETE FROM saved_tracks WHERE id = :id")
    suspend fun deleteTrackById(id: String)
}

@Database(entities = [TrackEntity::class], version = 1, exportSchema = false)
abstract class SvaraDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
}
