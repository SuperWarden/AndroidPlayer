package com.rcode.player.lesson10

import android.app.Application
import com.rcode.player.lesson10.playback.PlayerConnection
import com.rcode.player.lesson11.PlayerPrefs

class PlayerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PlayerConnection.init(this)
        PlayerPrefs.applyTheme(this)
    }
}