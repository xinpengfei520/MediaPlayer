package com.xpf.mediaplayer.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.bean.Playlist

/**
 * 播放列表的本地存储（SharedPreferences + Gson）。
 */
object PlaylistManager {

    private const val PREF_NAME = "playlists"
    private const val KEY_PLAYLISTS = "playlists"

    private val gson = Gson()
    private val type = object : TypeToken<MutableList<Playlist>>() {}.type

    private fun load(context: Context): MutableList<Playlist> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PLAYLISTS, null)
        if (raw.isNullOrEmpty()) return mutableListOf()
        return try {
            gson.fromJson<MutableList<Playlist>>(raw, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }

    private fun save(context: Context, playlists: List<Playlist>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PLAYLISTS, gson.toJson(playlists))
            .apply()
    }

    fun getAll(context: Context): List<Playlist> {
        return load(context).sortedBy { it.id }
    }

    fun get(context: Context, id: Long): Playlist? {
        return load(context).firstOrNull { it.id == id }
    }

    fun create(context: Context, name: String): Playlist {
        val playlists = load(context)
        val playlist = Playlist(
            id = System.currentTimeMillis(),
            name = name,
            items = mutableListOf()
        )
        playlists.add(playlist)
        save(context, playlists)
        return playlist
    }

    fun rename(context: Context, id: Long, name: String) {
        val playlists = load(context)
        playlists.firstOrNull { it.id == id }?.name = name
        save(context, playlists)
    }

    fun delete(context: Context, id: Long) {
        val playlists = load(context)
        playlists.removeAll { it.id == id }
        save(context, playlists)
    }

    /**
     * 添加去重后的条目，返回新增数量。
     */
    fun addItems(context: Context, id: Long, items: List<MediaItem>): Int {
        val playlists = load(context)
        val playlist = playlists.firstOrNull { it.id == id } ?: return 0
        val existing = playlist.items.mapNotNull { it.data }.toHashSet()
        var added = 0
        for (item in items) {
            val path = item.data ?: continue
            if (existing.contains(path)) continue
            playlist.items.add(item)
            existing.add(path)
            added++
        }
        save(context, playlists)
        return added
    }

    fun removeItem(context: Context, id: Long, path: String?) {
        if (path.isNullOrEmpty()) return
        val playlists = load(context)
        playlists.firstOrNull { it.id == id }?.items?.removeAll { it.data == path }
        save(context, playlists)
    }

    fun count(context: Context, playlist: Playlist): Int = playlist.items.size
}
