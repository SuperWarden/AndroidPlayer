package com.rcode.player.lesson13

import android.content.Context
import com.rcode.player.lesson09.Track
import com.rcode.player.lesson12.DemoTracks
import com.rcode.player.lesson12.PlayerDatabase
import com.rcode.player.lesson12.TrackDao
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class TrackRepository(context: Context) {
    private val dao: TrackDao = PlayerDatabase.get(context).trackDao()

    suspend fun loadLibrary(simulateSlow: Boolean = false): List<Track> {
        if (simulateSlow) delay(20.seconds)
        if (dao.countTracks() == 0) dao.insertAll(DemoTracks.all)
        return dao.getAll()
    }

    suspend fun addTrack(track: Track): Boolean {
        val url = track.previewUrl
        val byUrl = !url.isNullOrBlank() && dao.findByPreviewURL(url) != null
        val byName = dao.findByPreviewTitleAndArtist(track.title, track.artist) != null
        if (byUrl || byName) return false
        dao.insertTrack(track)
        return true
    }
    suspend fun deleteTrack(track: Track) = dao.deleteTrack(track)
    suspend fun updateTrack(newTrack: Track) = dao.updateTrack(newTrack)
    suspend fun getFavorites(): List<Track> = dao.getFavorites()
}