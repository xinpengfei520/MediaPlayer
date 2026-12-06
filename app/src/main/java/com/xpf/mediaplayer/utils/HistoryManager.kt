package com.xpf.mediaplayer.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.xpf.mediaplayer.bean.MediaItem

/**
 * 本地播放历史，使用 SharedPreferences + Gson 持久化。
 *
 * 列表里的时长单位不统一（本地媒体是毫秒，在线视频/音乐是秒），
 * 这里统一归一化为毫秒，方便历史页面用 [Utils.stringForTime] 展示。
 */
object HistoryManager {

    private const val PREF_NAME = "play_history"
    private const val KEY_ITEMS = "items"
    private const val MAX_SIZE = 50

    private val gson = Gson()

    /**
     * 记录一条播放历史：按 data（没有则用 name）去重，最近播放的排在最前面。
     */
    fun record(context: Context, item: MediaItem?) {
        if (item == null) return
        val key = item.data ?: item.name ?: return

        val items = getHistory(context)
        items.removeAll { (it.data ?: it.name) == key }
        items.add(0, normalize(item))
        while (items.size > MAX_SIZE) {
            items.removeAt(items.size - 1)
        }

        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, gson.toJson(items))
            .apply()
    }

    /**
     * 读取全部播放历史，损坏的数据直接忽略。
     */
    fun getHistory(context: Context): ArrayList<MediaItem> {
        val json = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS, null) ?: return ArrayList()
        return try {
            val type = object : TypeToken<ArrayList<MediaItem>>() {}.type
            gson.fromJson<ArrayList<MediaItem>>(json, type) ?: ArrayList()
        } catch (e: Exception) {
            ArrayList()
        }
    }

    fun remove(context: Context, key: String?) {
        if (key.isNullOrEmpty()) return
        val items = getHistory(context)
        items.removeAll { (it.data ?: it.name) == key }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, gson.toJson(items))
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    /**
     * 复制一份用于持久化的数据，顺便把秒级时长转换成毫秒。
     */
    private fun normalize(item: MediaItem): MediaItem {
        val normalized = MediaItem()
        normalized.id = item.id
        normalized.albumId = item.albumId
        normalized.name = item.name
        normalized.artist = item.artist
        normalized.data = item.data
        normalized.desc = item.desc
        normalized.imageUrl = item.imageUrl
        normalized.size = item.size
        // 1~999 视作秒（在线数据），其余保持毫秒（本地媒体）
        normalized.duration =
            if (item.duration in 1L..999L) item.duration * 1000 else item.duration
        return normalized
    }
}
