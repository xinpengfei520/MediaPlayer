package com.xpf.mediaplayer.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.xpf.mediaplayer.bean.MediaItem

/**
 * 我的收藏，保存在本地 SharedPreferences。
 */
object FavoritesManager {

    private const val PREF_NAME = "favorites"
    private const val KEY_ITEMS = "items"

    private val gson = Gson()

    fun getAll(context: Context): ArrayList<MediaItem> {
        val json = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS, null) ?: return ArrayList()
        return try {
            val type = object : TypeToken<ArrayList<MediaItem>>() {}.type
            gson.fromJson<ArrayList<MediaItem>>(json, type) ?: ArrayList()
        } catch (e: Exception) {
            ArrayList()
        }
    }

    fun isFavorite(context: Context, item: MediaItem): Boolean {
        val key = keyOf(item)
        if (key.isEmpty()) return false
        return getAll(context).any { keyOf(it) == key }
    }

    /**
     * @return true 表示新加入收藏，false 表示已存在
     */
    fun add(context: Context, item: MediaItem): Boolean {
        val key = keyOf(item)
        if (key.isEmpty()) return false
        val items = getAll(context)
        if (items.any { keyOf(it) == key }) {
            return false
        }
        items.add(0, copyOf(item))
        save(context, items)
        return true
    }

    fun remove(context: Context, key: String?) {
        if (key.isNullOrEmpty()) return
        val items = getAll(context)
        items.removeAll { keyOf(it) == key }
        save(context, items)
    }

    private fun save(context: Context, items: ArrayList<MediaItem>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ITEMS, gson.toJson(items))
            .apply()
    }

    private fun keyOf(item: MediaItem): String = item.data ?: item.name ?: ""

    private fun copyOf(item: MediaItem): MediaItem {
        return MediaItem().apply {
            id = item.id
            albumId = item.albumId
            name = item.name
            duration = item.duration
            size = item.size
            artist = item.artist
            data = item.data
            desc = item.desc
            imageUrl = item.imageUrl
        }
    }
}
