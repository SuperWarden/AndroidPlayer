package com.rcode.player.lesson12

import com.rcode.player.R
import com.rcode.player.lesson09.Track


object DemoTracks {

    fun coverFor(track: Track): Int =
        all.find { it.title.equals(track.title, ignoreCase = true) } ?.coverResId ?: track.coverResId

    val all = listOf(
        Track("Neon Drive", "RCode Studio", 20, R.drawable.neon_drive, R.raw.neon_drive, playsCount = 72, id = 0),
        Track("Midnight Coffee", "RCode Studio", 25, R.drawable.midnight_coffee, R.raw.midnight_coffee, playsCount = 41, id = 1),
        Track("Sunrise Run", "RCode Studio", 16, R.drawable.sunrise_run, R.raw.sunrise_run, playsCount = 88, id = 2),
        Track("Deep Space", "RCode Studio", 16, R.drawable.deep_space, R.raw.deep_space, playsCount = 19, id = 3),
        Track("Pixel Dance", "RCode Studio", 14, R.drawable.pixel_dance, R.raw.pixel_dance, playsCount = 63, id = 4),
        Track("City Lights", "RCode Studio", 20, R.drawable.neon_drive, R.raw.neon_drive, playsCount = 12, id = 5),
        Track("Rain On Glass", "RCode Studio", 25, R.drawable.midnight_coffee, R.raw.midnight_coffee, playsCount = 54, id = 6),
        Track("Morning Metro", "RCode Studio", 16, R.drawable.sunrise_run, R.raw.sunrise_run, playsCount = 7, id = 7),
        Track("Orbit", "RCode Studio", 16, R.drawable.deep_space, R.raw.deep_space, playsCount = 101, id = 8),
        Track("Arcade Night", "RCode Studio", 14, R.drawable.pixel_dance, R.raw.pixel_dance, playsCount = 33, id = 9)
    )
}

object Library {
    var tracks: List<Track> = emptyList()
}
