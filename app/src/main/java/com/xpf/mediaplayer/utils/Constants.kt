package com.xpf.mediaplayer.utils

/**
 * Created by Vance on 2016/10/8.
 * Function:常量类
 */
object Constants {

    /**
     * 在线音乐：Audius 公开 API（无需 Key），热门榜单，可直接播放完整曲目。
     */
    const val ONLINE_MUSIC_URL =
        "https://api.audius.co/v1/tracks/trending?app_name=MediaPlayer&limit=30"

    /**
     * Audius 曲目播放地址前缀
     */
    const val AUDIUS_STREAM_BASE = "https://api.audius.co/v1/tracks/"

    const val AUDIUS_APP_NAME = "MediaPlayer"
}
