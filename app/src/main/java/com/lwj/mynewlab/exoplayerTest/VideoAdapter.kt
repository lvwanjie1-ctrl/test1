package com.lwj.mynewlab.exoplayerTest

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.media3.ui.PlayerView
import com.lwj.mynewlab.R

class VideoAdapter(private val videoList: List<VideoItem>) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    class VideoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // TODO: 待放开
//        val container: FrameLayout = view.findViewById(R.id.video_container)
        // You can add cover image views here
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        // Create a simple layout programmatically if XML is not preferred, 
        // but for ViewPager2, an XML is usually cleaner.
        // For now, I'll assume an XML exists or I'll create the view structure here.
        val frameLayout = FrameLayout(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            // TODO: 待放开
//            id = R.id.video_container
        }
        return VideoViewHolder(frameLayout)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        // Data binding logic (e.g., showing cover)
    }

    override fun getItemCount(): Int = videoList.size
}
