package com.xpf.mediaplayer.utils

import android.content.Context
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem

/**
 * 在线视频页使用的公开示例视频（W3C / Video.js / MDN）。
 * 这些地址均可直接在线播放，无需任何 API Key。
 */
object SampleVideos {

    fun list(context: Context): ArrayList<MediaItem> {
        val blender = context.getString(R.string.sample_blender_source)
        return arrayListOf(
            item(
                context.getString(R.string.sample_sintel_trailer),
                blender,
                "https://media.w3.org/2010/05/sintel/trailer.mp4",
                "https://media.w3.org/2010/05/sintel/poster.png",
                52
            ),
            item(
                context.getString(R.string.sample_bbb_trailer),
                blender,
                "https://media.w3.org/2010/05/bunny/trailer.mp4",
                "https://media.w3.org/2010/05/bunny/poster.png",
                33
            ),
            item(
                context.getString(R.string.sample_bbb),
                blender,
                "https://media.w3.org/2010/05/bunny/movie.mp4",
                "https://media.w3.org/2010/05/bunny/poster.png",
                596
            ),
            item(
                context.getString(R.string.sample_html5),
                context.getString(R.string.sample_w3c_source),
                "https://media.w3.org/2010/05/video/movie_300.mp4",
                "https://media.w3.org/2010/05/video/poster.png",
                30
            ),
            item(
                context.getString(R.string.sample_oceans),
                context.getString(R.string.sample_videojs_source),
                "https://vjs.zencdn.net/v/oceans.mp4",
                "https://vjs.zencdn.net/v/oceans.png",
                46
            ),
            item(
                context.getString(R.string.sample_flower),
                context.getString(R.string.sample_mdn_source),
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
