package com.rcode.player.lesson10.playback

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

@SuppressLint("StaticFieldLeak")
object PlayerConnection {
    private var future: ListenableFuture<MediaController>? = null
    private var controllerRef: MediaController? = null
    private val pending = ArrayDeque<(MediaController) -> Unit>()

    val controller: MediaController?
        get() = controllerRef

    fun init(context: Context) {
        if (future != null) return
        val appContext = context.applicationContext
        val token = SessionToken (
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )

        val connection = MediaController.Builder(appContext, token).buildAsync()
        future = connection

        connection.addListener({
            controllerRef = try {
                connection.get()
            } catch (_: Throwable) {
                null
            }

            val ready = controllerRef
            if (ready != null) {
                while (pending.isNotEmpty()) {
                    pending.removeFirst().invoke(ready)
                }
            } else {
                pending.clear()
            }
        }, ContextCompat.getMainExecutor(appContext))
    }


    fun whenReady(action: (MediaController) -> Unit) {
        val current = controllerRef
        if (current != null) {
            action(current)
        } else {
            pending.addLast(action)
        }
    }
}