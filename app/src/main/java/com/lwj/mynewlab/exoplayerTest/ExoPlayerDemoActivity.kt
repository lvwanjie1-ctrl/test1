package com.lwj.mynewlab.exoplayerTest

import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.viewpager2.widget.ViewPager2

/**
 * 短视频上下滑动 Demo
 * 核心设计：
 * 1. ViewPager2 负责滑动
 * 2. 复用单个 ExoPlayer 实例
 * 3. 监听 ViewPager2 状态，在页面切换时移动 PlayerView 并播放
 */
class ExoPlayerDemoActivity : ComponentActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var videoAdapter: VideoAdapter
    private var exoPlayer: ExoPlayer? = null
    private var playerView: PlayerView? = null

    private val videoList = listOf(
        VideoItem("1", "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
        VideoItem("2", "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
        VideoItem("3", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
        VideoItem("4", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. 初始化播放器和视图
        setupPlayer()
        
        // 2. 初始化 ViewPager2
        setupViewPager()
    }

    private fun setupPlayer() {
        exoPlayer = ExoPlayer.Builder(this).build()
        playerView = PlayerView(this).apply {
            useController = false // 短视频通常隐藏控制栏
            player = exoPlayer
        }
    }

    private fun setupViewPager() {
        viewPager = ViewPager2(this).apply {
            orientation = ViewPager2.ORIENTATION_VERTICAL
            offscreenPageLimit = 1 // 预加载：至少预加载前后一页
        }
        setContentView(viewPager)

        videoAdapter = VideoAdapter(videoList)
        viewPager.adapter = videoAdapter

        // 3. 核心逻辑：监听页面切换
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                playVideoAt(position)
            }
        })
    }

    private fun playVideoAt(position: Int) {
        val videoItem = videoList[position]
        
        // 4. 实现复用：将 PlayerView 从旧容器移除，加入新容器
        val viewHolder = (viewPager.getChildAt(0) as ViewGroup).getChildAt(position) as? ViewGroup
        // 注意：实际开发中建议通过 recyclerView.findViewHolderForAdapterPosition 获取
        
        // 这里简化演示：寻找当前 Page 里的 container
        // 找到 ViewAdapter 中定义的 FrameLayout
        val recyclerView = viewPager.getChildAt(0) as androidx.recyclerview.widget.RecyclerView
        val holder = recyclerView.findViewHolderForAdapterPosition(position) as? VideoAdapter.VideoViewHolder
        
        holder?.itemView?.let { container ->
            // 将 playerView 移动到当前的 item 容器中
            val parent = playerView?.parent as? ViewGroup
            parent?.removeView(playerView)
            (container as ViewGroup).addView(playerView, 0)
            
            // 5. 播放新视频
            exoPlayer?.apply {
                setMediaItem(androidx.media3.common.MediaItem.fromUri(videoItem.videoUrl))
                prepare()
                playWhenReady = true
            }
        }
    }

    override fun onStop() {
        super.onStop()
        exoPlayer?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        exoPlayer?.release()
        exoPlayer = null
    }
}
