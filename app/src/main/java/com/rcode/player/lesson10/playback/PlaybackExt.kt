package com.rcode.player.lesson10.playback

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import com.rcode.player.lesson09.Track
import androidx.core.net.toUri

fun Track.toMediaItem(context: Context): MediaItem {
    val uri = if (!previewUrl.isNullOrBlank()) {
        previewUrl.toUri()
    } else {
        "android.resource://${context.packageName}/$rawResId".toUri()
    }
    val artwork = if (!artworkUrl.isNullOrBlank()) {
        artworkUrl.toUri()
    } else if (coverResId != 0) {
        "android.resource://${context.packageName}/$coverResId".toUri()
    } else {
        null
    }
    return MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(artist)
                .setArtworkUri(artwork)
                .build()
        )
        .build()
}

fun MediaController.playTracks(context: Context, tracks: List<Track>, startIndex: Int) {
    if (tracks.isEmpty()) return
    val index = startIndex.coerceIn(0, tracks.lastIndex)
    setMediaItems(tracks.map { it.toMediaItem(context) }, index, 0L)
    prepare()
    play()
}
