package com.xpf.mediaplayer.utils

import com.xpf.mediaplayer.bean.MediaItem

/**
 * 在线视频页使用的公开示例视频（W3C / Video.js / MDN）。
 * 这些地址均可直接在线播放，无需任何 API Key。
 */
object SampleVideos {

    fun list(): ArrayList<MediaItem> {
        return arrayListOf(
            item(
                "Sintel 预告片",
                "Blender Foundation · 公开示例",
                "https://media.w3.org/2010/05/sintel/trailer.mp4",
                "https://media.w3.org/2010/05/sintel/poster.png",
                52
            ),
            item(
                "Big Buck Bunny 预告片",
                "Blender Foundation · 公开示例",
                "https://media.w3.org/2010/05/bunny/trailer.mp4",
                "https://media.w3.org/2010/05/bunny/poster.png",
                33
            ),
            item(
                "Big Buck Bunny",
                "Blender Foundation · 公开示例",
                "https://media.w3.org/2010/05/bunny/movie.mp4",
                "https://media.w3.org/2010/05/bunny/poster.png",
                596
            ),
            item(
                "HTML5 Video",
                "W3C · 公开示例",
                "https://media.w3.org/2010/05/video/movie_300.mp4",
                "https://media.w3.org/2010/05/video/poster.png",
                30
            ),
            item(
                "Oceans",
                "Video.js · 公开示例",
                "https://vjs.zencdn.net/v/oceans.mp4",
                "https://vjs.zencdn.net/v/oceans.png",
                46
            ),
            item(
                "Flower",
                "MDN · 公开示例",
                "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4",
                "https://media.w3.org/2010/05/video/poster.png",
                15
            )
        )
    }

    private fun item(
        name: String,
        desc: String,
        url: String,
        cover: String,
        durationSeconds: Long
    ): MediaItem {
        return MediaItem().apply {
            this.name = name
            this.desc = desc
            data = url
            imageUrl = cover
            duration = durationSeconds
        }
    }
}
