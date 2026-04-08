package com.lwj.mynewlab.exoplayerTest.mvi

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * MVI ViewModel - 处理所有业务逻辑，管理State和Intent
 */
class ExoPlayerViewModel(
    application: Application,
    private val repository: ExoPlayerRepository = ExoPlayerRepository()
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(ExoPlayerState())
    val state: StateFlow<ExoPlayerState> = _state.asStateFlow()

    private var exoPlayer: ExoPlayer? = null

    fun processIntent(intent: ExoPlayerIntent) {
        viewModelScope.launch {
            when (intent) {
                is ExoPlayerIntent.InitializePlayer -> initializePlayer()
                is ExoPlayerIntent.PageSelected -> handlePageSelected(intent.position)
                is ExoPlayerIntent.PlayVideo -> playVideo(intent.position)
                is ExoPlayerIntent.PausePlayer -> pausePlayer()
                is ExoPlayerIntent.ResumePlayer -> resumePlayer()
                is ExoPlayerIntent.ReleasePlayer -> releasePlayer()
            }
        }
    }

    private fun initializePlayer() {
        // 创建播放器
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(getApplication()).build()
        }

        // 加载视频列表
        val videoList = repository.getVideoList()
        updateState {
            it.copy(
                videoList = videoList,
                isLoading = false
            )
        }

        // 播放第一个视频
        if (videoList.isNotEmpty()) {
            playVideo(0)
        }
    }

    private fun handlePageSelected(position: Int) {
        // 页面切换时自动播放该位置的视频
        playVideo(position)
    }

    private fun playVideo(position: Int) {
        val currentState = _state.value
        
        // 检查位置是否有效
        if (position < 0 || position >= currentState.videoList.size) {
            return
        }

        val videoItem = currentState.videoList[position]
        exoPlayer?.apply {  
            setMediaItem(MediaItem.fromUri(videoItem.videoUrl))
            prepare()
            playWhenReady = true
        }

        updateState {
            it.copy(
                currentPosition = position,
                isPlaying = true,
                currentUrl = videoItem.videoUrl,
                error = null
            )
        }
    }

    private fun pausePlayer() {
        exoPlayer?.playWhenReady = false
        updateState {
            it.copy(isPlaying = false)
        }
    }

    private fun resumePlayer() {
        exoPlayer?.playWhenReady = true
        updateState {
            it.copy(isPlaying = true)
        }
    }

    private fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun updateState(reducer: (ExoPlayerState) -> ExoPlayerState) {
        _state.value = reducer(_state.value)
    }

    fun getExoPlayer(): ExoPlayer? = exoPlayer

    override fun onCleared() {
        super.onCleared()
        releasePlayer()
    }
}


