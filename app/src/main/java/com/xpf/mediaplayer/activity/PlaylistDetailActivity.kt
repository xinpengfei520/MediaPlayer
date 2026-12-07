package com.xpf.mediaplayer.activity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.bean.Playlist
import com.xpf.mediaplayer.utils.PlaylistManager
import com.xpf.mediaplayer.utils.Utils
import com.xpf.mediaplayer.widget.AppPopup
import java.util.Locale

/**
 * 播放列表详情：查看、播放、移除条目。
 */
class PlaylistDetailActivity : AppCompatActivity() {

    private var playlistId = 0L
    private var playlist: Playlist? = null
    private var listView: ListView? = null
    private var tvEmpty: TextView? = null
    private var adapter: MediaAdapter? = null
    private val utils = Utils()

    private val audioExtensions = setOf(
        "mp3", "m4a", "aac", "flac", "wav", "ogg", "opus", "wma"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist_detail)

        playlistId = intent.getLongExtra(EXTRA_PLAYLIST_ID, 0L)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        listView = findViewById(R.id.listView)
        tvEmpty = findViewById(R.id.tv_empty)

        listView?.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val item = playlist?.items?.getOrNull(position) ?: return@OnItemClickListener
            playItem(item)
        }
        listView?.setOnItemLongClickListener { _, _, position, _ ->
            val item = playlist?.items?.getOrNull(position) ?: return@setOnItemLongClickListener false
            showRemoveDialog(item)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadPlaylist()
    }

    private fun loadPlaylist() {
        val loaded = PlaylistManager.get(this, playlistId)
        if (loaded == null) {
            finish()
            return
        }
        playlist = loaded
        supportActionBar?.title = loaded.name

        if (loaded.items.isEmpty()) {
            adapter = null
            listView?.adapter = null
            tvEmpty?.visibility = View.VISIBLE
        } else {
            adapter = MediaAdapter()
            listView?.adapter = adapter
            tvEmpty?.visibility = View.GONE
        }
    }

    private fun playItem(item: MediaItem) {
        val path = item.data
        if (path.isNullOrEmpty()) return

        if (isAudio(item)) {
            startActivity(
                Intent(this, AudioPlayerActivity::class.java)
                    .putExtra("audio_path", path)
                    .putExtra("notification", false)
            )
            return
        }

        val videos = playlist?.items?.filter { !isAudio(it) }.orEmpty()
        val index = videos.indexOfFirst { it.data == path }
        if (index < 0) return
        val intent = Intent(this, SystemPlayerActivity::class.java)
        val bundle = Bundle()
        bundle.putSerializable("medialist", ArrayList(videos))
        intent.putExtra("position", index)
        intent.putExtras(bundle)
        startActivity(intent)
    }

    private fun showRemoveDialog(item: MediaItem) {
        AppPopup.confirm(
            this,
            getString(R.string.playlist_remove_title),
            getString(R.string.playlist_remove_message, item.name ?: ""),
            positive = getString(R.string.playlist_remove),
            onPositive = {
                PlaylistManager.removeItem(this, playlistId, item.data)
                loadPlaylist()
            }
        )
    }

    private fun renamePlaylist() {
        val current = playlist ?: return
        AppPopup.input(
            this,
            getString(R.string.playlist_rename),
            getString(R.string.playlist_name_hint),
            initial = current.name,
            positive = getString(R.string.common_ok),
            onPositive = { value ->
                val name = value.trim()
                if (name.isEmpty()) return@input
                PlaylistManager.rename(this, playlistId, name)
                loadPlaylist()
            }
        )
    }

    private fun deletePlaylist() {
        val current = playlist ?: return
        AppPopup.confirm(
            this,
            getString(R.string.playlist_delete),
            getString(R.string.playlist_delete_message, current.name),
            positive = getString(R.string.common_delete),
            onPositive = {
                PlaylistManager.delete(this, playlistId)
                finish()
            }
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, MENU_RENAME, 0, getString(R.string.playlist_rename))
        menu.add(1, MENU_DELETE, 1, getString(R.string.playlist_delete))
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            MENU_RENAME -> {
                renamePlaylist()
                return true
            }
            MENU_DELETE -> {
                deletePlaylist()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private fun isAudio(item: MediaItem): Boolean {
        val extension = item.data?.substringAfterLast('.', "")?.lowercase(Locale.ROOT) ?: ""
        return audioExtensions.contains(extension)
    }

    private inner class MediaAdapter : BaseAdapter() {
        override fun getCount(): Int = playlist?.items?.size ?: 0

        override fun getItem(position: Int): Any? = playlist?.items?.getOrNull(position)

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView
                ?: View.inflate(this@PlaylistDetailActivity, R.layout.item_playlist_media, null)
            val item = playlist?.items?.getOrNull(position) ?: return view
            val duration = utils.stringForTime(item.duration.toInt())
            val description = if (isAudio(item)) {
                val artist = item.artist
                if (artist.isNullOrEmpty() || artist == "<unknown>") duration else "$artist · $duration"
            } else {
                duration
            }
            view.findViewById<TextView>(R.id.tv_name).text = item.name
            view.findViewById<TextView>(R.id.tv_desc).text = description
            return view
        }
    }

    companion object {
        const val EXTRA_PLAYLIST_ID = "playlist_id"
        private const val MENU_RENAME = 1
        private const val MENU_DELETE = 2
    }
}
