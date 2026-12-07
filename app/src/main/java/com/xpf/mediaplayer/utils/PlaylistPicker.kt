package com.xpf.mediaplayer.utils

import android.content.Context
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.widget.AppPopup

/**
 * 选择已有播放列表或新建后加入。
 */
object PlaylistPicker {

    fun show(context: Context, items: List<MediaItem>, onDone: (String) -> Unit) {
        if (items.isEmpty()) return
        val playlists = PlaylistManager.getAll(context)
        val options = playlists.map { it.name } + context.getString(R.string.playlist_new)
        AppPopup.menu(
            context,
            context.getString(R.string.playlist_add_to),
            options
        ) { which ->
            if (which < playlists.size) {
                val playlist = playlists[which]
                val added = PlaylistManager.addItems(context, playlist.id, items)
                onDone(
                    if (added > 0) {
                        context.getString(R.string.playlist_added, added, playlist.name)
                    } else {
                        context.getString(R.string.playlist_added_none)
                    }
                )
            } else {
                AppPopup.input(
                    context,
                    context.getString(R.string.playlist_new),
                    context.getString(R.string.playlist_name_hint),
                    positive = context.getString(R.string.common_ok),
                    onPositive = { value ->
                        val name = value.trim()
                        if (name.isEmpty()) return@input
                        val playlist = PlaylistManager.create(context, name)
                        val added = PlaylistManager.addItems(context, playlist.id, items)
                        onDone(
                            if (added > 0) {
                                context.getString(R.string.playlist_added, added, name)
                            } else {
                                context.getString(R.string.playlist_added_none)
                            }
                        )
                    }
                )
            }
        }
    }
}
