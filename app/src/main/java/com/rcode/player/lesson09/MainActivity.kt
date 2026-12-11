package com.rcode.player.lesson09

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rcode.player.R
import com.rcode.player.lesson10.PlayerActivity
import com.rcode.player.lesson11.SettingsActivity
import com.rcode.player.lesson12.DemoTracks
import com.rcode.player.lesson12.Library
import com.rcode.player.lesson13.TrackRepository
import com.rcode.player.lesson14.network.Network
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TrackAdapter
    private lateinit var tvCount: TextView
    private lateinit var etSearch: EditText
    private lateinit var repository: TrackRepository

    private var beforeSearch: List<Track> = DemoTracks.all

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = TrackRepository(this)

        tvCount = findViewById(R.id.tvCount)
        etSearch = findViewById(R.id.etSearch)

        adapter = TrackAdapter(
            onTrackClick = { track ->
                adapter.selectedId = track.id
                startActivity(Intent(this, PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_TRACK_ID, track.id)
                })
            },
            onDelete = { _ -> },
            onAddTrack = {track -> addTrackFromSearch(track)}
        )

        findViewById<RecyclerView>(R.id.rvTracks).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<ImageButton>(R.id.btnSearch).setOnClickListener {
            searchItunes()
        }
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                searchItunes()
                true
            } else {
                false
            }
        }

        showList(beforeSearch)
    }

    private fun searchItunes() {
        val query = etSearch.text.toString().trim()
        if (query.isEmpty()) {
            showList(beforeSearch)
            return
        }

        hideKeyboard()
        lifecycleScope.launch {
            try {
                val found = withContext(Dispatchers.IO) {
                    Network.searchTracks(query)
                }.mapIndexed { index, track ->
                    track.copy(id = -(index + 1))
                }
                showList(found)
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    R.string.network_error,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showList(list: List<Track>) {
        Library.tracks = list
        adapter.selectedId = -1
        adapter.submit(list)
        tvCount.text = if (list.isEmpty()) {
            getString(R.string.search_empty)
        } else {
            resources.getQuantityString(R.plurals.tracks_count, list.size, list.size)
        }
    }

    private fun hideKeyboard() {
        getSystemService(InputMethodManager::class.java)
            ?.hideSoftInputFromWindow(etSearch.windowToken, 0)
    }

    private fun addTrackFromSearch(track: Track) {
        lifecycleScope.launch {
            val added = withContext(Dispatchers.IO) { repository.addTrack(track) }
            if (!added) {
                Toast.makeText(this@MainActivity, R.string.track_already,
                    Toast.LENGTH_SHORT).show()
                return@launch
            }
            Toast.makeText(this@MainActivity, R.string.track_added,
                Toast.LENGTH_SHORT).show()
            loadTracks()
        }
    }

    private fun loadTracks() {
        lifecycleScope.launch {
            val list = withContext(Dispatchers.IO) { repository.loadLibrary() }
            showList(list)
        }
    }
}