package com.rcode.player.lesson09

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.Layout
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.bumptech.glide.Glide
import com.rcode.player.R
import com.rcode.player.lesson12.DemoTracks

class TrackAdapter(
    private val onTrackClick: (Track) -> Unit,
    private val onDelete: (Track) -> Unit = {},
    private val onTrackLongClick: (Track) -> Unit = {},
    private val onAddTrack: (Track) -> Unit = {},
    private val onFavoriteClick: (Track) -> Unit = {}
) : RecyclerView.Adapter<TrackAdapter.TrackViewHolder>() {

    private val TAG: String = "TrackAdapter"

    private val tracks = mutableListOf<Track>()
    var selectedId: Int = -1
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var searchMode: Boolean = false
        @SuppressLint("NotifyDataSetChanged")
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<Track>) {
        tracks.clear()
        tracks.addAll(list)
        notifyDataSetChanged()
    }

    fun currentList(): MutableList<Track> = tracks

    class TrackViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCover: ImageView = view.findViewById(R.id.ivCover)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvArtist: TextView = view.findViewById(R.id.tvArtist)
        val btnMore: ImageView = view.findViewById(R.id.btnMore)
        val btnAdd: ImageView = view.findViewById(R.id.btnAdd)
        val btnFavorite: ImageButton = view.findViewById(R.id.btnFavorite)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_track, parent, false)
        return TrackViewHolder(view)
    }

    override fun getItemCount() = tracks.size

    @OptIn(UnstableApi::class)
    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        val track = tracks[position]
        val context = holder.itemView.context
        val playing = track.id == selectedId

        holder.btnAdd.visibility = if (searchMode) View.VISIBLE else View.GONE
        holder.btnFavorite.visibility = if (searchMode) View.GONE else View.VISIBLE
        holder.tvTitle.text = track.title
        holder.tvTitle.setTextColor(
            ContextCompat.getColor(context, if (playing) R.color.accent else R.color.text_primary)
        )
        val kind = if (track.previewUrl != null) {
            context.getString(R.string.badge_preview)
        } else {
            context.getString(R.string.badge_demo)
        }
        holder.tvArtist.text = context.getString(
            R.string.track_meta,
            track.artist,
            kind,
            formatDuration(track.durationSec)
        )

        val coverRes = DemoTracks.coverFor(track)
        val image: Any = when {
            !track.artworkUrl.isNullOrBlank() -> track.artworkUrl
            coverRes != 0 -> coverRes
            else -> R.drawable.cover_placeholder
        }
        Glide.with(holder.ivCover)
            .load(image)
            .placeholder(R.drawable.cover_placeholder)
            .error(R.drawable.cover_placeholder)
            .into(holder.ivCover)

        holder.itemView.setBackgroundColor(Color.TRANSPARENT)
        holder.btnMore.setOnClickListener {
            PopupMenu(context, holder.btnMore).apply {
                menu.add(0, 0, 0, R.string.delete_track)
                setOnMenuItemClickListener {
                    onDelete(track)
                    Log.i(TAG, "On delete called")
                    true
                }
                show()
            }
        }
        holder.itemView.setOnClickListener { onTrackClick(track) }
        holder.itemView.setOnLongClickListener {
            onTrackLongClick(track)
            true
        }

        holder.btnAdd.setOnClickListener { onAddTrack(track) }

        holder.btnFavorite.setImageResource(
            if (track.isFavorite == true) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )

        holder.btnFavorite.imageTintList = android.content.res.ColorStateList.valueOf(
            ContextCompat.getColor(
                context,
                if (track.isFavorite == true) R.color.accent else R.color.text_secondary
            )
        )
        holder.btnFavorite.setOnClickListener { onFavoriteClick(track) }
    }
}
