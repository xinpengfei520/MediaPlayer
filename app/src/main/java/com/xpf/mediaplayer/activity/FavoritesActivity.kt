package com.xpf.mediaplayer.activity

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.xpf.mediaplayer.R
import com.xpf.mediaplayer.adapter.HistoryAdapter
import com.xpf.mediaplayer.bean.MediaItem
import com.xpf.mediaplayer.utils.FavoritesManager

/**
 * 我的收藏页面。
 */
class FavoritesActivity : AppCompatActivity() {

    private var listView: ListView? = null
    private var tvEmpty: TextView? = null
    private var favorites: ArrayList<MediaItem>? = null
    private var adapter: HistoryAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val toolbar = findViewById<View>(R.id.toolbar) as Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "我的收藏"
        toolbar.setNavigationOnClickListener { finish() }

        listView = findViewById(R.id.listView)
        tvEmpty = findViewById(R.id.tv_empty)
        tvEmpty?.text = "暂无收藏"

        listView!!.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val items = favorites ?: return@OnItemClickListener
            if (position < 0 || position >= items.size) return@OnItemClickListener
            val intent = Intent(this, SystemPlayerActivity::class.java)
            val bundle = Bundle()
            bundle.putSerializable("medialist", arrayListOf(items[position]))
            intent.putExtra("position", 0)
            intent.putExtras(bundle)
            startActivity(intent)
        }
        listView!!.setOnItemLongClickListener { _, _, position, _ ->
            showRemoveDialog(position)
            true
        }

        loadFavorites()
    }

    override fun onResume() {
        super.onResume()
        loadFavorites()
    }

    private fun loadFavorites() {
        favorites = FavoritesManager.getAll(this)
        if (favorites.isNullOrEmpty()) {
            adapter = null
            listView?.adapter = null
            tvEmpty?.visibility = View.VISIBLE
        } else {
            adapter = HistoryAdapter(this, favorites!!)
            listView?.adapter = adapter
            tvEmpty?.visibility = View.GONE
        }
    }

    private fun showRemoveDialog(position: Int) {
        val items = favorites ?: return
        if (position < 0 || position >= items.size) return
        val item = items[position]
        AlertDialog.Builder(this)
            .setTitle("取消收藏")
            .setMessage("确定将「${item.name}」移出收藏吗？")
            .setPositiveButton("移出") { _, _ ->
                FavoritesManager.remove(this, item.data ?: item.name)
                loadFavorites()
            }
            .setNegativeButton("取消", null)
            .show()
    }
}
