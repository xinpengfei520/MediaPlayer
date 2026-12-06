package com.xpf.mediaplayer.utils

/**
 * Created by Vance on 2016/10/8.
 * Function:常量类
 */
object Constants {

    /**
     * 搜索的路径
     */
    const val NET_SEARCH_URL = "http://hot.news.cntv.cn/index.php?controller=list&action=searchList&sort=date&n=20&wd="

    /**
     * 在线音乐：iTunes Search API（无需 Key，返回封面与 30 秒试听地址）。
     * 默认查询周杰伦，country=us 以获得带 previewUrl 的结果。
     */
    const val ONLINE_MUSIC_URL =
        "https://itunes.apple.com/search?term=%E5%91%A8%E6%9D%B0%E4%BC%A6&country=us&media=music&limit=20"
}
