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

    suspend fun addTrack(track: Track) = dao.addTrack(track)
    suspend fun deleteTrack(track: Track) = dao.deleteTrack(track)
    suspend fun updateTrack(newTrack: Track) = dao.updateTrack(newTrack)
    suspend fun getFavorites(): List<Track> = dao.getFavorite()
}