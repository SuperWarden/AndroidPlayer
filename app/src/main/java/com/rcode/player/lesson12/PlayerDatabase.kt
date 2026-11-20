package com.rcode.player.lesson12

import android.content.Context
import androidx.media3.common.Player
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rcode.player.lesson09.Track

@Database(entities = [Track::class], version = 1, exportSchema = false)
abstract class PlayerDatabase : RoomDatabase() {

    abstract fun trackDao(): TrackDao

    companion object {
        @Volatile
        private var instance: PlayerDatabase? = null

        fun get(context: Context): PlayerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PlayerDatabase::class.java,
                    "music.db"
                ).build().also { instance = it }
            }
    }
}