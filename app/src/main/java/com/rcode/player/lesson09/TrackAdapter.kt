package com.rcode.player.lesson09

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.rcode.player.R

class TrackAdapter (
    private val tracks: List<Track>,
    private val onTrackClick: (Track) -> Unit = {}

) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TrackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_track, parent, false)
        return TrackViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TrackViewHolder,
        position: Int
    ) {
        val track = tracks[position]
        holder.tvTitle.text = track.title
        holder.tvArtist.text = "${track.artist}   ${formatDuration(track.durationSec)}"
        holder.ivColor.setImageResource(track.coverResId)
        holder.tvHot.visibility = if (track.playsCount >= 30) View.VISIBLE else View.INVISIBLE
        holder.itemView.setOnClickListener { onTrackClick }
    }

    override fun getItemCount(): Int {
        return tracks.size
    }

    class TrackViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivColor: ImageView = view.findViewById(R.id.ivCover)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvArtist: TextView = view.findViewById(R.id.tvArtist)
        val tvHot: TextView = view.findViewById(R.id.tvHot)
    }
}