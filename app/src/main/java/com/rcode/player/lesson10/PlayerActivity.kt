package com.rcode.player.lesson10

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rcode.player.R
import com.rcode.player.lesson09.Track
import com.rcode.player.lesson09.formatDuration
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import com.bumptech.glide.Glide
import com.rcode.player.lesson10.playback.PlayerConnection
import com.rcode.player.lesson10.playback.playTracks
import com.rcode.player.lesson12.DemoTracks
import com.rcode.player.lesson12.Library

/**
 * УРОК 10 · экран плеера. Эталон.
 *
 * Плеер живёт в PlaybackService. Здесь только кнопки и перемотка.
 * Закрытие экрана музыку не останавливает.
 */
class PlayerActivity : AppCompatActivity() {

    private lateinit var ivCover: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvArtist: TextView
    private lateinit var tvCurrent: TextView
    private lateinit var tvTotal: TextView
    private lateinit var seekBar: SeekBar
    private lateinit var btnPlay: ImageButton

    private var requestedId: Int = -1
    private var dragging = false
    private var listenerAttached = false

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) = renderTransport()
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = showCurrent()
        override fun onPlaybackStateChanged(playbackState: Int) {
            renderTransport()
            showCurrent()
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            Toast.makeText(this@PlayerActivity, R.string.playback_error, Toast.LENGTH_SHORT).show()
        }
    }

    private val updater = object : Runnable {
        override fun run() {
            val player = PlayerConnection.controller
            if (player != null && player.isPlaying && !dragging && player.duration > 0) {
                seekBar.max = player.duration.toInt()
                seekBar.progress = player.currentPosition.toInt()
                tvCurrent.text = formatDuration((player.currentPosition / 1000).toInt())
                tvTotal.text = formatDuration((player.duration / 1000).toInt())
            }
            seekBar.postDelayed(this, 500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)
        ivCover = findViewById(R.id.ivCover)
        tvTitle = findViewById(R.id.tvTitle)
        tvArtist = findViewById(R.id.tvArtist)
        tvCurrent = findViewById(R.id.tvCurrent)
        tvTotal = findViewById(R.id.tvTotal)
        seekBar = findViewById(R.id.seekBar)
        btnPlay = findViewById(R.id.btnPlay)

        requestedId = intent.getIntExtra(EXTRA_TRACK_ID, -1)
        Library.tracks.find { it.id == requestedId }?.let { show(it) }

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        btnPlay.setOnClickListener { toggle() }
        findViewById<ImageButton>(R.id.btnPrev).setOnClickListener {
            PlayerConnection.whenReady { it.seekToPrevious() }
        }
        findViewById<ImageButton>(R.id.btnNext).setOnClickListener {
            PlayerConnection.whenReady { it.seekToNext() }
        }
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) tvCurrent.text = formatDuration(progress / 1000)
            }

            override fun onStartTrackingTouch(bar: SeekBar?) {
                dragging = true
            }

            override fun onStopTrackingTouch(bar: SeekBar?) {
                dragging = false
                PlayerConnection.whenReady { it.seekTo(seekBar.progress.toLong()) }
            }
        })

        PlayerConnection.whenReady { controller ->
            val index = Library.tracks.indexOfFirst { it.id == requestedId }
            val currentId = controller.currentMediaItem?.mediaId
            if (index >= 0 && currentId != requestedId.toString()) {
                controller.playTracks(this, Library.tracks, index)
            }
            if (!listenerAttached) {
                controller.addListener(listener)
                listenerAttached = true
            }
            renderTransport()
            showCurrent()
        }
    }

    override fun onStart() {
        super.onStart()
        seekBar.post(updater)
    }

    override fun onStop() {
        seekBar.removeCallbacks(updater)
        super.onStop()
    }

    override fun onDestroy() {
        PlayerConnection.controller?.removeListener(listener)
        super.onDestroy()
    }

    private fun toggle() {
        PlayerConnection.whenReady { player ->
            if (player.isPlaying) player.pause() else player.play()
        }
    }

    private fun renderTransport() {
        val playing = PlayerConnection.controller?.isPlaying == true
        btnPlay.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        btnPlay.contentDescription = getString(if (playing) R.string.pause else R.string.play)
    }

    private fun showCurrent() {
        val id = PlayerConnection.controller?.currentMediaItem?.mediaId?.toIntOrNull() ?: return
        Library.tracks.find { it.id == id }?.let { show(it) }
        val duration = PlayerConnection.controller?.duration ?: return
        if (duration > 0) {
            seekBar.max = duration.toInt()
            tvTotal.text = formatDuration((duration / 1000).toInt())
        }
    }

    private fun show(track: Track) {
        tvTitle.text = track.title
        tvArtist.text = track.artist
        tvTotal.text = formatDuration(track.durationSec)
        val coverRes = DemoTracks.coverFor(track)
        when {
            !track.artworkUrl.isNullOrBlank() -> Glide.with(this)
                .load(track.artworkUrl)
                .placeholder(R.drawable.cover_placeholder)
                .error(R.drawable.cover_placeholder)
                .into(ivCover)
            coverRes != 0 -> ivCover.setImageResource(coverRes)
            else -> ivCover.setImageResource(R.drawable.cover_placeholder)
        }
    }

    companion object {
        const val EXTRA_TRACK_ID = "track_id"
    }
}