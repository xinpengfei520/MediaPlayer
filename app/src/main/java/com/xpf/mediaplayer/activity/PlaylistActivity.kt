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
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.bean.Playlist
import com.xpf.mediaplayer.utils.PlaylistManager
import com.xpf.mediaplayer.widget.AppPopup

/**
 * 播放列表主页。
 */
class PlaylistActivity : AppCompatActivity() {

    private var listView: ListView? = null
    private var tvEmpty: TextView? = null
    private var playlists: List<Playlist> = emptyList()
    private var adapter: PlaylistAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.playlist_title)
        toolbar.setNavigationOnClickListener { finish() }

        listView = findViewById(R.id.listView)
        tvEmpty = findViewById(R.id.tv_empty)

        listView?.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val playlist = playlists.getOrNull(position) ?: return@OnItemClickListener
            startActivity(
                Intent(this, PlaylistDetailActivity::class.java)
                    .putExtra(PlaylistDetailActivity.EXTRA_PLAYLIST_ID, playlist.id)
            )
        }
        listView?.setOnItemLongClickListener { _, _, position, _ ->
            showPlaylistMenu(position)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadPlaylists()
    }

    private fun loadPlaylists() {
        playlists = PlaylistManager.getAll(this)
        if (playlists.isEmpty()) {
            adapter = null
            listView?.adapter = null
            tvEmpty?.visibility = View.VISIBLE
        } else {
            adapter = PlaylistAdapter()
            listView?.adapter = adapter
            tvEmpty?.visibility = View.GONE
        }
    }

    private fun createPlaylist() {
        AppPopup.input(
            this,
            getString(R.string.playlist_new),
            getString(R.string.playlist_name_hint),
            positive = getString(R.string.common_ok),
            onPositive = { value ->
                val name = value.trim()
                if (name.isEmpty()) {
                    return@input
                }
                PlaylistManager.create(this, name)
                Toast.makeText(this, getString(R.string.playlist_created, name), Toast.LENGTH_SHORT).show()
                loadPlaylists()
            }
        )
    }

    private fun showPlaylistMenu(position: Int) {
        val playlist = playlists.getOrNull(position) ?: return
        AppPopup.menu(
            this,
            playlist.name,
            listOf(getString(R.string.playlist_rename), getString(R.string.playlist_delete))
        ) { which ->
            when (which) {
                0 -> renamePlaylist(playlist)
                1 -> deletePlaylist(playlist)
            }
        }
    }

    private fun renamePlaylist(playlist: Playlist) {
        AppPopup.input(
            this,
            getString(R.string.playlist_rename),
            getString(R.string.playlist_name_hint),
            initial = playlist.name,
            positive = getString(R.string.common_ok),
            onPositive = { value ->
                val name = value.trim()
                if (name.isEmpty()) return@input
                PlaylistManager.rename(this, playlist.id, name)
                loadPlaylists()
            }
        )
    }

    private fun deletePlaylist(playlist: Playlist) {
        AppPopup.confirm(
            this,
            getString(R.string.playlist_delete),
            getString(R.string.playlist_delete_message, playlist.name),
            positive = getString(R.string.common_delete),
            onPositive = {
                PlaylistManager.delete(this, playlist.id)
                loadPlaylists()
            }
        )
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, MENU_NEW, 0, getString(R.string.playlist_new))
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
            MENU_NEW -> {
                createPlaylist()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    private inner class PlaylistAdapter : BaseAdapter() {
        override fun getCount(): Int = playlists.size

        override fun getItem(position: Int): Any? = playlists.getOrNull(position)

        override fun getItemId(position: Int): Long = playlists.getOrNull(position)?.id ?: 0L

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: View.inflate(this@PlaylistActivity, R.layout.item_playlist, null)
            val playlist = playlists[position]
            view.findViewById<TextView>(R.id.tv_name).text = playlist.name
            view.findViewById<TextView>(R.id.tv_count).text =
                getString(R.string.playlist_item_count, playlist.items.size)
            return view
        }
    }

    companion object {
        private const val MENU_NEW = 1
    }
}
