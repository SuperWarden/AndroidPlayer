package com.rcode.player.lesson09

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.rcode.player.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tracks = TrackRepository.tracks
        findViewById<TextView>(R.id.tvCount).text = formatTrack(resources, tracks.size);

        val rvTracks = findViewById<RecyclerView>(R.id.rvTracks)
        rvTracks.layoutManager = LinearLayoutManager(this)
        rvTracks.adapter = TrackAdapter(tracks) {
            Toast.makeText(this, getString(R.string.toast_will_play), Toast.LENGTH_SHORT).show()
        }
    }
}
