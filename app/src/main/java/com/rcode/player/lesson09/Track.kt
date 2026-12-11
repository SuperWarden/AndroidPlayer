package com.rcode.player.lesson09

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.rcode.player.R

@Entity(tableName = "tracks")
data class Track(
    val title: String,
    val artist: String,
    val durationSec: Int,
    val coverResId: Int = 0,
    val rawResId: Int = 0,
    val playsCount: Int = 0,
    val previewUrl: String? = null,
    val artworkUrl: String? = null,
    val isFavorite: Boolean? = false,
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0
)

fun formatDuration(sec: Int): String = "%d:%02d".format(sec / 60, sec % 60)
