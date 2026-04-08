package com.lwj.mynewlab.exoplayerTest.mvi

/**
 * Repository - 数据层，处理视频数据和播放器管理
 */
class ExoPlayerRepository {
    
    fun getVideoList(): List<VideoItemState> {
        return listOf(
            VideoItemState("1", "https://storage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
            VideoItemState("2", "https://storage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
            VideoItemState("3", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
            VideoItemState("4", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4")
        )
    }
}

