package com.lwj.mynewlab.exoplayerTest.mvi

/**
 * MVI State - 表示播放器的完整状态
 */
data class ExoPlayerState(
    val videoList: List<VideoItemState> = emptyList(),
    val currentPosition: Int = 0,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUrl: String? = null
)

data class VideoItemState(
    val id: String,
    val videoUrl: String,
    val coverUrl: String = ""
)

