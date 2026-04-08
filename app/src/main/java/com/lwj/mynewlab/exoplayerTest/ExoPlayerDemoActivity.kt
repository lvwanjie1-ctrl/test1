package com.lwj.mynewlab.exoplayerTest

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.media3.ui.PlayerView
import androidx.viewpager2.widget.ViewPager2
import com.lwj.mynewlab.exoplayerTest.mvi.ExoPlayerIntent
import com.lwj.mynewlab.exoplayerTest.mvi.ExoPlayerViewModel
import kotlinx.coroutines.launch

/**
 * 短视频上下滑动 Demo - MVI 架构版本
 * 
 * 核心设计（MVI Pattern）：
 * 1. State：完整的UI状态
 * 2. Intent：用户意图
 * 3. ViewModel：处理Intent并更新State
 * 4. View（Activity）：监听State变化并更新UI
 * 5. ViewPager2 负责滑动，复用单个 ExoPlayer 实例
 */
class ExoPlayerDemoActivity : ComponentActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var videoAdapter: VideoAdapter
    private var playerView: PlayerView? = null

    // 使用 ViewModel 处理业务逻辑
    private val viewModel: ExoPlayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 初始化 ViewPager2
        setupViewPager()
        
        // 初始化播放器和加载视频列表
        viewModel.processIntent(ExoPlayerIntent.InitializePlayer)
        
        // 订阅状态变化
        observeState()
    }

    private fun setupViewPager() {
        viewPager = ViewPager2(this).apply {
            orientation = ViewPager2.ORIENTATION_VERTICAL
            offscreenPageLimit = 1 // 预加载：至少预加载前后一页
        }
        setContentView(viewPager)

        videoAdapter = VideoAdapter(emptyList())
        viewPager.adapter = videoAdapter

        // 监听页面切换事件
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                // 发送 Intent：页面已选择
                viewModel.processIntent(ExoPlayerIntent.PageSelected(position))
            }
        })
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                // 当视频列表更新时，刷新Adapter
                if (state.videoList.isNotEmpty() && videoAdapter.videoList.isEmpty()) {
                    val videoItems = state.videoList.map { 
                        VideoItem(it.id, it.videoUrl, it.coverUrl)
                    }
                    updateAdapter(videoItems)
                }
                
                // 当播放位置改变时，移动PlayerView并播放
                attachPlayerViewToCurrentPage(state.currentPosition)
            }
        }
    }

    private fun updateAdapter(videoList: List<VideoItem>) {
        val newAdapter = VideoAdapter(videoList)
        viewPager.adapter = newAdapter
    }

    private fun attachPlayerViewToCurrentPage(position: Int) {
        val exoPlayer = viewModel.getExoPlayer() ?: return
        
        // 创建或获取 PlayerView
        if (playerView == null) {
            playerView = PlayerView(this).apply {
                useController = false // 短视频通常隐藏控制栏
                player = exoPlayer
            }
        }

        // 获取当前页面的容器
        val recyclerView = viewPager.getChildAt(0) as? androidx.recyclerview.widget.RecyclerView
        recyclerView?.let {
            val holder = recyclerView.findViewHolderForAdapterPosition(position) as? VideoAdapter.VideoViewHolder
            
            holder?.itemView?.let { container ->
                // 将 playerView 从旧容器移除
                val parent = playerView?.parent as? ViewGroup
                parent?.removeView(playerView)
                
                // 添加到新容器
                (container as ViewGroup).addView(playerView, 0)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // 发送 Intent：暂停播放
        viewModel.processIntent(ExoPlayerIntent.PausePlayer)
    }

    override fun onResume() {
        super.onResume()
        // 发送 Intent：继续播放
        viewModel.processIntent(ExoPlayerIntent.ResumePlayer)
    }

    override fun onDestroy() {
        super.onDestroy()
        // 发送 Intent：释放资源
        viewModel.processIntent(ExoPlayerIntent.ReleasePlayer)
    }
}
