package com.lwj.mynewlab.exoplayerTest.mvi

/**
 * MVI Intent - 表示用户意图和事件
 */
sealed class ExoPlayerIntent {
    data object InitializePlayer : ExoPlayerIntent()
    data class PlayVideo(val position: Int) : ExoPlayerIntent()
    data class PageSelected(val position: Int) : ExoPlayerIntent()
    data object PausePlayer : ExoPlayerIntent()
    data object ResumePlayer : ExoPlayerIntent()
    data object ReleasePlayer : ExoPlayerIntent()
}

