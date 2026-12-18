package com.rcode.player.lesson12

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rcode.player.lesson09.Track

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY id DESC")
    suspend fun getAll(): List<Track>

    @Query("SELECT * FROM tracks WHERE isFavorite = 1 ORDER BY id DESC")
    suspend fun getFavorites(): List<Track>

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun countTracks(): Int

    @Query("SELECT * FROM tracks WHERE previewUrl = :url LIMIT 1")
    suspend fun findByPreviewURL(url: String): Track?

    @Query("SELECT * FROM tracks WHERE title = :title AND artist = :artist LIMIT 1")
    suspend fun findByPreviewTitleAndArtist(title: String, artist: String): Track?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: Track): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<Track>)

    @Update
    suspend fun updateTrack(track: Track)

    @Delete
    suspend fun deleteTrack(track: Track)
}