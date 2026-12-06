package com.xpf.mediaplayer.bean

import java.io.Serializable

/**
 * Created by Vance on 2016/9/28.
 * Function : 代表一个视频或者一个音频
 */
class MediaItem : Serializable {

    var id: Long = 0
    var albumId: Long = 0
    var bucket: String? = null
    var name: String? = null
    var duration: Long = 0
    var size: Long = 0
    var artist: String? = null
    var data: String? = null

    /**
     * 描述
     */
    var desc: String? = null
    var imageUrl: String? = null

    override fun toString(): String {
        return "MediaItem{" +
                "name='" + name + '\'' +
                ", duration=" + duration +
                ", size=" + size +
                ", artist='" + artist + '\'' +
                ", data='" + data + '\'' +
                ", desc='" + desc + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                '}'
    }
}
