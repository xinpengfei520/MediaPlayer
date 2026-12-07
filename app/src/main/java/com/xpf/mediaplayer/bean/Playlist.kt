package com.xpf.mediaplayer.bean

/**
 * 本地播放列表，保存在 SharedPreferences 中。
 */
data class Playlist(
    var id: Long = 0L,
    var name: String = "",
    var items: MutableList<MediaItem> = mutableListOf()
)
