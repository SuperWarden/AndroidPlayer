package com.rcode.player.lesson09

import android.content.res.Resources
import com.rcode.player.R

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val durationSec: Int,
    val coverResId: Int,
    val rawResId: Int = 0,
    val playsCount: Int
)

fun formatDuration(sec: Int): String = "%d:%02d".format(sec / 60, sec % 60)
fun formatTrack(resources: Resources, cnt: Int): String {
    if (cnt < 20) {
        if (cnt % 10 == 0)
            return resources.getString(R.string.many).format(cnt)

        if (cnt == 1)
            return resources.getString(R.string.one).format(cnt)

        if (cnt <= 4)
            return resources.getString(R.string.few).format(cnt)

        return resources.getString(R.string.many).format(cnt)
    }

    if (cnt % 10 == 0)
        return resources.getString(R.string.many).format(cnt)

    if (cnt % 10 == 1)
        return resources.getString(R.string.one).format(cnt)

    if (cnt % 10 <= 4)
        return resources.getString(R.string.few).format(cnt)

    return resources.getString(R.string.many).format(cnt)
}

object TrackRepository {
    val tracks = mutableListOf(
        Track(0, "Neon Drive", "RCode Studio", 20, R.drawable.neon_drive, playsCount = 72),
        Track(1, "Midnight Coffee", "RCode Studio", 25, R.drawable.midnight_coffee, playsCount = 41),
        Track(2, "Sunrise Run", "RCode Studio", 16, R.drawable.sunrise_run, playsCount = 88),
        Track(3, "Deep Space", "RCode Studio", 16, R.drawable.deep_space, playsCount = 19),
        Track(4, "Pixel Dance", "RCode Studio", 14, R.drawable.pixel_dance, playsCount = 63),
        Track(5, "City Lights", "RCode Studio", 20, R.drawable.neon_drive, playsCount = 12),
        Track(6, "Rain On Glass", "RCode Studio", 25, R.drawable.midnight_coffee, playsCount = 54),
        Track(7, "Morning Metro", "RCode Studio", 16, R.drawable.sunrise_run, playsCount = 7),
        Track(8, "Orbit", "RCode Studio", 16, R.drawable.deep_space, playsCount = 101),
        Track(9, "Arcade Night", "RCode Studio", 14, R.drawable.pixel_dance, playsCount = 33)
    )
}