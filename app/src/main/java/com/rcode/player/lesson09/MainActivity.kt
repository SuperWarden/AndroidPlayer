package com.rcode.player.lesson09

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.rcode.player.R
import com.rcode.player.lesson10.PlayerActivity
import com.rcode.player.lesson11.PlayerPrefs
import com.rcode.player.lesson11.SettingsActivity
import com.rcode.player.lesson12.DemoTracks
import com.rcode.player.lesson12.Library
import com.rcode.player.lesson12.PlayerDatabase
import com.rcode.player.lesson13.TrackRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TrackAdapter
    private lateinit var tvCount: TextView
    private lateinit var progress: ProgressBar
    private lateinit var repository: TrackRepository

    private val askNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = TrackRepository(this)
        progress = findViewById(R.id.progress)
        tvCount = findViewById(R.id.tvCount)
        adapter = TrackAdapter(
            onTrackClick = { track ->
                PlayerPrefs.saveLastTrackId(this, track.id)
                adapter.selectedId = track.id
                startActivity(Intent(this, PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_TRACK_ID, track.id)
                })
            },
            onDelete = { track -> deleteTrack(track) },
            onTrackLongClick = { track -> deleteTrack(track) }
        )
        adapter.selectedId = PlayerPrefs.lastTrackId(this)

        findViewById<RecyclerView>(R.id.rvTracks).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        askNotificationPermission()
        loadTracks(true)
    }

    private fun loadTracks(simulateSlow: Boolean = false) {
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            val list = withContext(Dispatchers.IO) {
                repository.loadLibrary(simulateSlow)
            }
            Library.tracks = list
            adapter.submit(list)
            tvCount.text = resources.getQuantityString(R.plurals.tracks_count, list.size, list.size)
            progress.visibility = View.GONE
        }
    }

    private fun deleteTrack(track: Track) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteTrack(track)
            }
            loadTracks(true)
        }
    }

    private fun askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
