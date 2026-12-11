package com.rcode.player.lesson14.network

import com.google.gson.annotations.SerializedName
import com.rcode.player.lesson09.Track

data class ITunesResponse(
    @SerializedName("resultCount") val resultCount: Int = 0,
    @SerializedName("results") val results: List<ITunesTrack> = emptyList()
)

data class ITunesTrack(
    @SerializedName("trackName") val trackName: String? = null,
    @SerializedName("artistName") val artistName: String? = null,
    @SerializedName("artworkUrl100") val artworkUrl: String? = null,
    @SerializedName("previewUrl") val previewUrl: String? = null,
    @SerializedName("trackTimeMillis") val trackTimeMillis: Int? = null
)

fun ITunesTrack.toTrack(): Track? {
    val preview = previewUrl ?: return null
    return Track(
        title = trackName.orEmpty().ifEmpty { "Без названия" },
        artist = artistName.orEmpty().ifEmpty { "Без автора" },
        durationSec = (trackTimeMillis?.div(1000) ?: 30).coerceAtMost(30),
        previewUrl = preview,
        artworkUrl = artworkUrl?.replace("100x100", "300x300")
    )
}
